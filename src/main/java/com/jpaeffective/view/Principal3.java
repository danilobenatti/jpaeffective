package com.jpaeffective.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.List;

import com.jpaeffective.dao.impl.EmployeeDAOImpl;
import com.jpaeffective.model.Employee;
import com.jpaeffective.model.enums.Gender;
import com.jpaeffective.service.impl.EmployeeServiceImpl;

import lombok.extern.log4j.Log4j2;

@Log4j2
public class Principal3 {
	
	public static void main(String[] args) {
		
		Employee newEmployee = Employee.builder()
				.firstName("John")
				.lastName("Smith")
				.gender(Gender.MALE)
				.birthDate(LocalDate.of(1982, Month.JULY, 3))
				.hiringDate(LocalDate.now(ZoneId.systemDefault()).minusYears(6).minusMonths(3))
				.register("EMP-001")
				.salary(new BigDecimal("7500.00"))
				.build();
		
		EmployeeServiceImpl service = new EmployeeServiceImpl(new EmployeeDAOImpl());
		
		Employee employee = service.hire(newEmployee);
		log.info(employee);
		
		Employee employeeRaised = service.applySalaryRaise(newEmployee.getId(), new BigDecimal("10.00"));
		log.info(employeeRaised);
		
		List<Employee> employees = service.findAll(0, 10);
		employees.forEach(log::info);
	}
	
}
