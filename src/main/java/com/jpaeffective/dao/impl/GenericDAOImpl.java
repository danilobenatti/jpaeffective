package com.jpaeffective.dao.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.jpaeffective.base.FilterCriteria;
import com.jpaeffective.base.SortOrder;
import com.jpaeffective.base.SortOrder.SortDirection;
import com.jpaeffective.config.JpaUtils;
import com.jpaeffective.dao.GenericDAO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

/**
 * Abstract base implementation of {@link GenericDAO} backed by the JPA
 * Criteria API and thread-scoped {@link EntityManager} instances provided by
 * {@link JpaUtils}.
 *
 * @param <E> the managed entity type
 * @param <I> the primary key type
 */
public abstract class GenericDAOImpl<E, I> implements GenericDAO<E, I> {
	
	private final Class<E> clazzEntity;
	
	protected GenericDAOImpl(Class<E> clazzEntity) {
		this.clazzEntity = Objects.requireNonNull(clazzEntity, "");
	}
	
	protected EntityManager getEntityManager() {
		return JpaUtils.getEntityManager();
	}
	
	@Override
	public E save(E entity) {
		Objects.requireNonNull(entity, "Entity must not be null.");
		EntityManager em = getEntityManager();
		Object identifier = em.getEntityManagerFactory().getPersistenceUnitUtil().getIdentifier(entity);
		if (identifier == null) {
			em.persist(entity);
			return entity;
		}
		return em.merge(entity);
	}
	
	@Override
	public List<E> saveAll(Collection<E> entities) {
		Objects.requireNonNull(entities, "Entities must not be null.");
		EntityManager em = getEntityManager();
		List<E> list = new ArrayList<>(entities.size());
		
		int batchSize = 50;
		int count = 0;
		
		for (E entity : entities) {
			list.add(save(entity));
			count++;
			if (count % batchSize == 0) {
				em.flush();
				em.clear();
			}
		}
		return list;
	}
	
	@Override
	public void delete(E entity) {
		EntityManager em = getEntityManager();
		em.remove(em.contains(entity) ? entity : em.merge(entity));
	}
	
	@Override
	public void deleteById(I id) {
		findById(id).ifPresent(this::delete);
	}
	
	@Override
	public Optional<E> findById(I id) {
		return Optional.ofNullable(getEntityManager().find(clazzEntity, id));
	}
	
	@Override
	public List<E> findAll(int maxResult, int startPosition) {
		return findByCriteria(List.of(), List.of(), maxResult, startPosition);
	}
	
	@Override
	public boolean existsById(I id) {
		return findById(id).isPresent();
	}
	
	@Override
	public Long count(List<FilterCriteria<E, ?>> filters) {
		EntityManager em = getEntityManager();
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Long> cq = cb.createQuery(Long.class);
		Root<E> root = cq.from(clazzEntity);
		
		cq.select(cb.count(root));
		
		List<Predicate> predicates = buildPredicates(cb, root, filters);
		if (!predicates.isEmpty()) {
			cq.where(predicates.toArray(new Predicate[0]));
		}
		
		return em.createQuery(cq).getSingleResult();
	}
	
	@Override
	public List<E> findByCriteria(List<FilterCriteria<E, ?>> filters, List<SortOrder<E>> sorts, int maxResult,
			int startPosition) {
		EntityManager em = getEntityManager();
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<E> cq = cb.createQuery(clazzEntity);
		Root<E> root = cq.from(clazzEntity);
		
		cq.select(root);
		
		// Aplica os filtros (WHERE)
		List<Predicate> predicates = buildPredicates(cb, root, filters);
		if (!predicates.isEmpty()) {
			cq.where(predicates.toArray(new Predicate[0]));
		}
		
		// Aplica a ordenação na ordem exata da lista (ORDER BY)
		if (sorts != null && !sorts.isEmpty()) {
			List<Order> orders = new ArrayList<>();
			for (SortOrder<E> sort : sorts) {
				Path<?> path = root.get(sort.attribute());
				orders.add(sort.direction() == SortDirection.ASC ? cb.asc(path) : cb.desc(path));
			}
			cq.orderBy(orders);
		}
		
		TypedQuery<E> query = em.createQuery(cq);
		
		if (startPosition > 0) {
			query.setFirstResult(startPosition);
		}
		if (maxResult != Integer.MAX_VALUE && maxResult > 0) {
			query.setMaxResults(maxResult);
		}
		
		return query.getResultList();
	}
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<E> root, List<FilterCriteria<E, ?>> filters) {
		List<Predicate> predicates = new ArrayList<>();
		if (filters == null || filters.isEmpty()) {
			return predicates;
		}
		
		for (FilterCriteria<E, ?> filter : filters) {
			Path path = root.get(filter.attribute());
			Object val = filter.value();
			
			switch (filter.operator()) {
				case EQUALS -> predicates.add(cb.equal(path, val));
				case NOT_EQUALS -> predicates.add(cb.notEqual(path, val));
				case LIKE -> predicates.add(cb.like(path, "%" + val + "%"));
				case ILIKE -> predicates.add(cb.like(cb.lower(path), "%" + val.toString().toLowerCase() + "%"));
				case GREATER_THAN -> predicates.add(cb.greaterThan(path, (Comparable) val));
				case GREATER_THAN_OR_EQUAL -> predicates.add(cb.greaterThanOrEqualTo(path, (Comparable) val));
				case LESS_THAN -> predicates.add(cb.lessThan(path, (Comparable) val));
				case LESS_THAN_OR_EQUAL -> predicates.add(cb.lessThanOrEqualTo(path, (Comparable) val));
				case BETWEEN -> predicates.add(cb.between(path, (Comparable) val, (Comparable) filter.secondValue()));
				case IN -> {
					if (val instanceof Collection<?> col && !col.isEmpty()) {
						predicates.add(path.in(col));
					} else {
						// Evita erro de sintaxe SQL "IN ()" caso a lista esteja vazia
						predicates.add(cb.disjunction());
					}
				}
				case IS_NULL -> predicates.add(cb.isNull(path));
				case IS_NOT_NULL -> predicates.add(cb.isNotNull(path));
			}
		}
		return predicates;
	}
}
