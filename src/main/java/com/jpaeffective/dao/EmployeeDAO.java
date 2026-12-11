package com.jpaeffective.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.jpaeffective.model.Employee;

public interface EmployeeDAO extends GenericDAO<Employee, Long> {
	
	Optional<Employee> findByRegister(String register);

	List<Employee> findBySalaryGreaterThan(BigDecimal minSalary);

	List<Employee> findBySalaryLessThan(BigDecimal maxSalary);
	
	List<Employee> findHiredBetween(LocalDate startDate, LocalDate endDate);
	
}
