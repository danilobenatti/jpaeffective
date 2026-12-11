package com.jpaeffective.config;

import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

import org.apache.logging.log4j.LogManager;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.Persistence;
import lombok.extern.log4j.Log4j2;

/**
 * Utility class for managing JPA {@link EntityManagerFactory} backed by a
 * {@link HikariDataSource} connection pool, thread-scoped {@link EntityManager}
 * instances, and manual {@code RESOURCE_LOCAL} transactions.
 * <p>
 * Automatically initializes the HikariCP pool and {@link EntityManagerFactory}
 * upon class loading, registering a JVM shutdown hook to cleanly release both
 * JPA and connection pool resources.
 * </p>
 */
@Log4j2
public final class JpaUtils {
	
	private static final String PERSISTENCE_UNIT_NAME = "jpaeffectivePU";
	private static final EntityManagerFactory emf;
	private static final HikariDataSource dataSource;
	private static final ThreadLocal<EntityManager> threadLocal = new ThreadLocal<>();
	
	/**
	 * Private constructor to prevent instantiation of this utility class.
	 *
	 * @throws AssertionError always, if invoked via reflection
	 */
	private JpaUtils() {
		throw new AssertionError("Do not instantiate this utility class.");
	}
	
	static {
		try {
			HikariConfig config = new HikariConfig();
			config.setJdbcUrl("jdbc:postgresql://localhost:5432/jpaeffective");
			config.setUsername("postgres");
			config.setPassword("123456");
			config.setDriverClassName("org.postgresql.Driver");
			
			config.setPoolName("JpaEffectivePool");
			config.setMinimumIdle(3);
			config.setMaximumPoolSize(15);
			config.setConnectionTimeout(5000); // 5s to acquire a connection before timing out
			config.setIdleTimeout(300000); // 5m maximum idle time before closing
			config.setMaxLifetime(1800000); // 30m maximum connection lifetime
			
			config.addDataSourceProperty("reWriteBatchedInserts", "true");
			config.addDataSourceProperty("cachePrepStmts", "true");
			config.addDataSourceProperty("prepStmtCacheSize", "250");
			config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
			
			config.setLeakDetectionThreshold(10000);
			
			dataSource = new HikariDataSource(config);
			
			Map<String, HikariDataSource> jpaProperties = Map.of("jakarta.persistence.nonJtaDataSource", dataSource);
			
			emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME, jpaProperties);
			log.info("EntityManagerFactory and HikariCP pool successfully started.");
			
			Runtime.getRuntime().addShutdownHook(Thread.ofPlatform().name("jpa-shutdown-hook").unstarted(() -> {
				try {
					log.info("Shutdown hook activated. Closing JPA and HikariCP resources.");
					closeEntityManagerFactory();
				} finally {
					LogManager.shutdown();
				}
			}));
			
		} catch (Exception e) {
			log.error("Failed to initialize EntityManagerFactory or HikariCP.", e);
			throw new ExceptionInInitializerError(e);
		}
	}
	
	/**
	 * Retrieves the current thread's {@link EntityManager}, creating and binding a
	 * new one from the HikariCP-backed factory if none exists or if the existing
	 * instance is closed.
	 *
	 * @return the active {@link EntityManager} associated with the current thread
	 */
	public static EntityManager getEntityManager() {
		EntityManager em = threadLocal.get();
		if (em == null || !em.isOpen()) {
			threadLocal.remove();
			em = emf.createEntityManager();
			threadLocal.set(em);
		}
		return em;
	}
	
	/**
	 * Closes the current thread's {@link EntityManager} if open, returning its
	 * underlying connection to the HikariCP pool, and removes its reference from
	 * the {@link ThreadLocal} context to prevent memory leaks.
	 *
	 * @see EntityManager#isOpen()
	 * @see EntityManager#close()
	 * @see ThreadLocal#remove()
	 */
	public static void closeEntityManager() {
		EntityManager em = threadLocal.get();
		if (em != null) {
			try {
				if (em.isOpen()) {
					em.close();
				}
			} finally {
				threadLocal.remove();
			}
		}
	}
	
	/**
	 * Closes the global {@link EntityManagerFactory} and shuts down the
	 * {@link HikariDataSource} connection pool if they are currently open.
	 */
	public static void closeEntityManagerFactory() {
		try {
			if (emf != null && emf.isOpen()) {
				emf.close();
				log.info("EntityManagerFactory successfully closed.");
			}
		} finally {
			if (dataSource != null && !dataSource.isClosed()) {
				dataSource.close();
				log.info("HikariCP DataSource successfully closed.");
			}
		}
	}
	
	/**
	 * Safely rolls back an active transaction during exception handling, attaching
	 * any rollback failure as a suppressed exception to the original
	 * {@link Throwable}.
	 *
	 * @param transaction the {@link EntityTransaction} to roll back
	 * @param throwable   the original exception that triggered the rollback, may be
	 *                    {@code null}
	 */
	private static void rollbackIfActive(EntityTransaction transaction, Throwable throwable) {
		if (transaction != null && transaction.isActive()) {
			log.warn("Active transaction detected at close. Execute rollback.");
			try {
				transaction.rollback();
			} catch (Exception e) {
				log.error("Failed to perform automatic rollback", e);
				if (throwable != null) {
					throwable.addSuppressed(e);
				}
			}
		}
	}
	
	/**
	 * Executes a standalone, non-returning operation within a transaction.
	 * Recommended only for quick, independent script operations.
	 * 
	 * @param action the database operation to execute using the active
	 *               {@link EntityManager}
	 * @throws NullPointerException if {@code action} is {@code null}
	 */
	public static void execute(Consumer<EntityManager> action) {
		Objects.requireNonNull(action, "Action must not be null.");
		executeResult(em -> {
			action.accept(em);
			return null;
		});
	}
	
	/**
	 * Executes a transactional operation that returns a result.
	 * <p>
	 * Participates in an existing transaction if one is already active on the
	 * current thread; otherwise, starts a new transaction, commits upon completion,
	 * rolls back on failure, and closes the {@link EntityManager} automatically
	 * (releasing the connection back to HikariCP).
	 * </p>
	 *
	 * @param <R>    the type of the result returned by the operation
	 * @param action the transactional function to execute using the active
	 *               {@link EntityManager}
	 * @return the result produced by {@code action}
	 * @throws NullPointerException  if {@code action} is {@code null}
	 * @throws IllegalStateException if invoked inside an active read-only context
	 *                               where an {@link EntityManager} is open without
	 *                               an active transaction
	 * @throws RuntimeException      if an error occurs during transaction execution
	 *                               or commit
	 */
	public static <R> R executeResult(Function<EntityManager, R> action) {
		Objects.requireNonNull(action, "Action must not be null.");
		EntityManager existingEm = threadLocal.get();
		if (existingEm != null && existingEm.isOpen() && !existingEm.getTransaction().isActive()) {
			throw new IllegalStateException(
					"Cannot start a transactional operation inside an active read-only context.");
		}
		EntityTransaction et = null;
		boolean alreadyActive = false;
		try {
			EntityManager em = getEntityManager();
			et = em.getTransaction();
			alreadyActive = et.isActive();
			
			if (!alreadyActive) {
				et.begin();
			}
			R result = action.apply(em);
			
			if (!alreadyActive) {
				et.commit();
			}
			return result;
			
		} catch (Throwable t) {
			if (!alreadyActive) {
				rollbackIfActive(et, t);
			}
			throw exception(t);
			
		} finally {
			if (!alreadyActive) {
				closeEntityManager();
			}
		}
	}
	
	/**
	 * Executes a read-only operation without starting a database transaction,
	 * ensuring proper {@link EntityManager} lifecycle cleanup and connection
	 * release to HikariCP.
	 * <p>
	 * If an {@link EntityManager} is already bound to the current thread (e.g.,
	 * within an active transaction), this method participates in the existing
	 * context without closing it upon completion. Otherwise, it opens a new
	 * {@link EntityManager} with {@link FlushModeType#COMMIT} and closes it
	 * automatically in a {@code finally} block.
	 * </p>
	 *
	 * @param <R>    the type of the result returned by the query operation
	 * @param action the read-only function to execute using the active
	 *               {@link EntityManager}
	 * @return the result produced by {@code action}
	 * @throws NullPointerException if {@code action} is {@code null}
	 * @throws RuntimeException     if an error occurs during query execution
	 */
	public static <R> R executeReadOnly(Function<EntityManager, R> action) {
		Objects.requireNonNull(action, "Action must not be null.");
		EntityManager existingEm = threadLocal.get();
		boolean isNew = (existingEm == null || !existingEm.isOpen());
		
		try {
			EntityManager em = isNew ? getEntityManager() : existingEm;
			if (isNew) {
				em.setFlushMode(FlushModeType.COMMIT);
			}
			return action.apply(em);
		} catch (Throwable t) {
			throw exception(t);
		} finally {
			if (isNew) {
				closeEntityManager();
			}
		}
	}
	
	/**
	 * Executes a non-returning read-only operation without starting a database
	 * transaction, ensuring proper {@link EntityManager} lifecycle cleanup.
	 * <p>
	 * If an {@link EntityManager} is already bound to the current thread (e.g.,
	 * within an active transaction), this method participates in the existing
	 * context without closing it upon completion. Otherwise, it opens a new
	 * {@link EntityManager} with {@link FlushModeType#COMMIT} and closes it
	 * automatically in a {@code finally} block.
	 * </p>
	 *
	 * @param action the read-only operation to execute using the active
	 *               {@link EntityManager}
	 * @throws NullPointerException if {@code action} is {@code null}
	 * @throws RuntimeException     if an error occurs during operation execution
	 */
	public static void executeReadOnlyVoid(Consumer<EntityManager> action) {
		Objects.requireNonNull(action, "Action must not be null.");
		executeReadOnly(em -> {
			action.accept(em);
			return null;
		});
	}
	
	/**
	 * Wraps checked exceptions into an unchecked {@link RuntimeException},
	 * propagating existing {@link RuntimeException} and {@link Error} instances
	 * directly.
	 *
	 * @param t the caught {@link Throwable}
	 * @return a {@link RuntimeException} wrapping {@code t}, if not already
	 *         unchecked
	 */
	private static RuntimeException exception(Throwable t) {
		if (t instanceof RuntimeException re) {
			return re;
		}
		if (t instanceof Error err) {
			throw err;
		}
		return new RuntimeException(t);
	}
	
}
