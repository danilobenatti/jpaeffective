package com.jpaeffective.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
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
import com.jpaeffective.dao.EmployeeDAO;
import com.jpaeffective.model.Department;
import com.jpaeffective.model.Employee;
import com.jpaeffective.model.enums.Gender;

import jakarta.persistence.EntityManager;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceImplTest {
	
	@Mock
	private EmployeeDAO employeeDAO;

	@Mock
	private DepartmentDAO departmentDAO;

	@Mock
	private EntityManager entityManager;

	private MockedStatic<JpaUtils> jpaUtilsMock;
	private EmployeeServiceImpl employeeService;
	
	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		jpaUtilsMock = mockStatic(JpaUtils.class);

		// Simula a execução imediata dos lambdas passados para JpaUtils
		jpaUtilsMock.when(() -> JpaUtils.execute(any(Consumer.class))).thenAnswer(inv -> {
			Consumer<EntityManager> action = inv.getArgument(0);
			action.accept(entityManager);
			return null;
		});

		jpaUtilsMock.when(() -> JpaUtils.executeResult(any(Function.class))).thenAnswer(inv -> {
			Function<EntityManager, Object> action = inv.getArgument(0);
			return action.apply(entityManager);
		});

		jpaUtilsMock.when(() -> JpaUtils.executeReadOnly(any(Function.class))).thenAnswer(inv -> {
			Function<EntityManager, Object> action = inv.getArgument(0);
			return action.apply(entityManager);
		});

		// Ajuste conforme o construtor da sua EmployeeServiceImpl
		employeeService = new EmployeeServiceImpl(employeeDAO);
	}
	
	@AfterEach
	void tearDown() {
		jpaUtilsMock.close();
	}
	
	@Test
	@DisplayName("Deve validar que o JpaUtils.executeResult é invocado e persiste o funcionário")
	void shouldSaveEmployeeWithinTransaction() {
		Employee emp = Employee.builder()
				.firstName("Carlos")
				.lastName("Silva")
				.gender(Gender.MALE)
				.birthDate(LocalDate.of(1988, 4, 12))
				.hiringDate(LocalDate.of(2021, 8, 1))
				.register("EMP-500")
				.salary(new BigDecimal("6500.00"))
				.build();

		when(employeeDAO.save(emp)).thenReturn(emp);

		Employee saved = employeeService.hire(emp);

		assertNotNull(saved);
		verify(employeeDAO).save(emp);
		jpaUtilsMock.verify(() -> JpaUtils.executeResult(any()));
	}
	
	@Test
	@DisplayName("Deve buscar funcionários por salário mínimo dentro de contexto ReadOnly")
	void shouldFindEmployeesBySalaryGreaterThanInReadOnlyContext() {
		BigDecimal minSalary = new BigDecimal("5000.00");
		Employee emp = Employee.builder()
				.id(1L)
				.firstName("Ana")
				.lastName("Souza")
				.gender(Gender.FEMALE)
				.birthDate(LocalDate.of(1991, 2, 20))
				.hiringDate(LocalDate.of(2019, 5, 10))
				.register("EMP-501")
				.salary(new BigDecimal("8000.00"))
				.build();

		when(employeeDAO.findBySalaryGreaterThan(minSalary)).thenReturn(List.of(emp));

		List<Employee> result = employeeService.findBySalaryGreaterThan(minSalary);

		assertEquals(1, result.size());
		assertEquals("EMP-501", result.getFirst().getRegister());
		jpaUtilsMock.verify(() -> JpaUtils.executeReadOnly(any()));
	}
	
	@Test
	@DisplayName("Deve associar departamento existente ao funcionário")
	void shouldAssignDepartmentToEmployee() {
		Department dept = Department.builder().id(10L).code("IT-01").name("IT").build();
		Employee emp = Employee.builder()
				.id(20L)
				.firstName("Bruno")
				.lastName("Lima")
				.gender(Gender.MALE)
				.birthDate(LocalDate.of(1993, 7, 15))
				.hiringDate(LocalDate.of(2022, 1, 10))
				.register("EMP-502")
				.salary(new BigDecimal("5500.00"))
				.build();

		when(departmentDAO.findById(10L)).thenReturn(Optional.of(dept));
		when(employeeDAO.findById(20L)).thenReturn(Optional.of(emp));

		// Exemplo de fluxo de serviço orquestrando dois DAOs na mesma transação
		JpaUtils.execute(_ -> {
			Department foundDept = departmentDAO.findById(10L).orElseThrow();
			Employee foundEmp = employeeDAO.findById(20L).orElseThrow();
			foundDept.addEmployee(foundEmp);
			employeeDAO.save(foundEmp);
		});

		assertEquals(dept, emp.getDepartment());
		assertTrue(dept.getEmployees().contains(emp));
		verify(employeeDAO).save(emp);
	}
	
}
