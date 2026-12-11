package com.jpaeffective.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Function;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jpaeffective.config.JpaUtils;
import com.jpaeffective.dao.DepartmentDAO;
import com.jpaeffective.model.Department;
import com.jpaeffective.model.Employee;
import com.jpaeffective.model.enums.Gender;

import jakarta.persistence.EntityManager;

@ExtendWith(MockitoExtension.class)
public class DepartmentServiceImplTest {
	
	@Mock
	private DepartmentDAO departmentDAO;
	
	@Mock
	private EntityManager entityManager;
	
	private MockedStatic<JpaUtils> jpaUtilsMock;
	private DepartmentServiceImpl departmentService;
	
	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		jpaUtilsMock = mockStatic(JpaUtils.class);
		
		jpaUtilsMock.when(() -> JpaUtils.executeResult(any(Function.class)))
				.thenAnswer(inv -> ((Function<EntityManager, Object>) inv.getArgument(0)).apply(entityManager));
		jpaUtilsMock.when(() -> JpaUtils.executeReadOnly(any(Function.class)))
				.thenAnswer(inv -> ((Function<EntityManager, Object>) inv.getArgument(0)).apply(entityManager));
		
		departmentService = new DepartmentServiceImpl(departmentDAO);
	}
	
	@AfterEach
	void tearDown() {
		jpaUtilsMock.close();
	}
	
	@Test
	@DisplayName("Deve normalizar code (trim/uppercase) e name antes de salvar Department")
	void shouldNormalizeCodeAndNameOnSave() {
		Department dept = Department.builder()
				.code("  eng-01 ")
				.name("  Engineering  ")
				.build();
		when(departmentDAO.save(dept)).thenReturn(dept);
		
		Department saved = departmentService.save(dept);
		
		assertEquals("ENG-01", saved.getCode());
		assertEquals("Engineering", saved.getName());
		verify(departmentDAO).save(dept);
	}
	
	@Test
	@DisplayName("Deve desativar departamento quando não houver funcionários ativos")
	void shouldDeactivateDepartmentWithoutActiveEmployees() {
		Department dept = Department.builder()
				.id(5L)
				.code("OPS-01")
				.name("Operations")
				.active(true)
				.build();
		when(departmentDAO.findByIdWithEmployees(5L)).thenReturn(Optional.of(dept));
		when(departmentDAO.save(dept)).thenReturn(dept);
		
		Department result = departmentService.deactivate(5L);
		
		assertFalse(result.getActive());
		verify(departmentDAO).save(dept);
	}
	
	@Test
	@DisplayName("Deve impedir desativação de departamento com funcionários ativos")
	void shouldThrowExceptionWhenDeactivatingDepartmentWithActiveEmployees() {
		Department dept = Department.builder()
				.id(5L)
				.code("OPS-01")
				.name("Operations")
				.active(true)
				.build();
		
		Employee activeEmp = Employee.builder()
				.id(1L)
				.firstName("Ana")
				.lastName("Silva")
				.gender(Gender.FEMALE)
				.birthDate(LocalDate.of(1990, 1, 1))
				.hiringDate(LocalDate.of(2020, 1, 1))
				.register("EMP-10")
				.salary(new BigDecimal("5000.00"))
				.active(true)
				.build();
		dept.addEmployee(activeEmp);
		
		when(departmentDAO.findByIdWithEmployees(5L)).thenReturn(Optional.of(dept));
		
		assertThrows(IllegalStateException.class, () -> departmentService.deactivate(5L));
		verify(departmentDAO, never()).save(any());
	}
	
}
