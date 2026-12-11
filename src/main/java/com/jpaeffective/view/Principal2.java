package com.jpaeffective.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.jpaeffective.config.JpaUtils;
import com.jpaeffective.dao.impl.EmployeeDAOImpl;
import com.jpaeffective.model.Employee;
import com.jpaeffective.model.enums.Gender;

import lombok.extern.log4j.Log4j2;

@Log4j2
public class Principal2 {
	
	public static void main() {
		
		EmployeeDAOImpl employeeDAO = new EmployeeDAOImpl();
		
		Employee e1 = Employee.builder()
				.firstName("John")
				.lastName("Smith")
				.gender(Gender.MALE)
				.birthDate(LocalDate.of(1982, Month.JULY, 3))
				.hiringDate(LocalDate.now(ZoneId.systemDefault()).minusYears(6).minusMonths(3))
				.register("EMP-001")
				.salary(new BigDecimal("7500.00"))
				.build();
		
		Employee e2 = Employee.builder()
				.firstName("Sarah")
				.lastName("Jenkins")
				.gender(Gender.FEMALE)
				.birthDate(LocalDate.of(1988, Month.AUGUST, 24))
				.hiringDate(LocalDate.now(ZoneId.systemDefault()).minusYears(3).minusMonths(2))
				.register("EMP-002")
				.salary(new BigDecimal("4500.00"))
				.build();
		
		Set<Employee> employees = new HashSet<Employee>();
		employees.add(e1);
		employees.add(e2);
		log.info("Size of 'Set' before save (wait 2 persons): {}", employees.size());
		
		JpaUtils.execute(_ -> employeeDAO.saveAll(employees));
		
		log.info("Does 'Set' still contain 'e1' after the commit? {}", employees.contains(e1));
		
		List<Employee> employeesFromDb = JpaUtils.executeReadOnly(_ -> employeeDAO.findAll(50, 0));
		employees.addAll(employeesFromDb);
		
		log.info("Size of 'Set' after merge with database records (wait 2 persons): {}", employeesFromDb.size());
		employees.forEach(log::info);
		
	}
	
}
