package com.jpaeffective.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jpaeffective.model.Employee;
import com.jpaeffective.model.enums.Gender;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnitUtil;

@ExtendWith(MockitoExtension.class)
public class GenericDAOImplTest {
	
	@Mock
	private EntityManager entityManager;
	
	@Mock
	private EntityManagerFactory emf;
	
	@Mock
	private PersistenceUnitUtil persistenceUnitUtil;
	
	private EmployeeDAOImpl employeeDAO;
	
	@BeforeEach
	void setUp() {
		lenient().when(entityManager.getEntityManagerFactory()).thenReturn(emf);
		lenient().when(emf.getPersistenceUnitUtil()).thenReturn(persistenceUnitUtil);
		
		employeeDAO = new EmployeeDAOImpl() {
			@Override
			protected EntityManager getEntityManager() {
				return entityManager;
			}
		};
	}
	
	@Test
	@DisplayName("Deve chamar persist() quando a entidade for nova (id == null)")
	void shouldPersistNewEntity() {
		Employee newEmp = createEmployee(null, "EMP-001");
		when(persistenceUnitUtil.getIdentifier(newEmp)).thenReturn(null);

		Employee result = employeeDAO.save(newEmp);

		assertSame(newEmp, result);
		verify(entityManager).persist(newEmp);
		verify(entityManager, never()).merge(any());
	}
	
	@Test
	@DisplayName("Deve chamar merge() quando a entidade já possuir ID")
	void shouldMergeExistingEntity() {
		Employee existingEmp = createEmployee(10L, "EMP-010");
		Employee mergedEmp = createEmployee(10L, "EMP-010");

		when(persistenceUnitUtil.getIdentifier(existingEmp)).thenReturn(10L);
		when(entityManager.merge(existingEmp)).thenReturn(mergedEmp);

		Employee result = employeeDAO.save(existingEmp);

		assertSame(mergedEmp, result);
		verify(entityManager).merge(existingEmp);
		verify(entityManager, never()).persist(any());
	}
	
	@Test
	@DisplayName("Deve executar flush() e clear() a cada 50 registros no saveAll()")
	void shouldFlushAndClearEvery50EntitiesInSaveAll() {
		List<Employee> batchOf100 = IntStream.rangeClosed(1, 100)
				.mapToObj(i -> createEmployee(null, "EMP-" + i))
				.toList();

		when(persistenceUnitUtil.getIdentifier(any())).thenReturn(null);

		List<Employee> saved = employeeDAO.saveAll(batchOf100);

		assertEquals(100, saved.size());
		verify(entityManager, times(100)).persist(any(Employee.class));
		verify(entityManager, times(2)).flush();
		verify(entityManager, times(2)).clear();
	}
	
	@Test
	@DisplayName("Deve fazer merge antes de remove() quando a entidade estiver detached")
	void shouldMergeBeforeRemoveWhenEntityIsDetached() {
		Employee detached = createEmployee(5L, "EMP-005");
		Employee managed = createEmployee(5L, "EMP-005");

		when(entityManager.contains(detached)).thenReturn(false);
		when(entityManager.merge(detached)).thenReturn(managed);

		employeeDAO.delete(detached);

		verify(entityManager).merge(detached);
		verify(entityManager).remove(managed);
	}
	
	private Employee createEmployee(Long id, String register) {
		return Employee.builder()
				.id(id)
				.firstName("Test")
				.lastName("User")
				.gender(Gender.MALE)
				.birthDate(LocalDate.of(1990, 1, 1))
				.hiringDate(LocalDate.of(2020, 1, 1))
				.register(register)
				.salary(new BigDecimal("5000.00"))
				.build();
	}
	
}
