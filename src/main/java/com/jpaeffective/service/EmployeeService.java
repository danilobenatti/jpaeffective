package com.jpaeffective.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.jpaeffective.model.Employee;

public interface EmployeeService {
	
	Employee hire(Employee employee);
	
	Employee update(Employee employee);
	
	Employee applySalaryRaise(Long employeeId, BigDecimal percentage);
	
	void registerEmployeeDeath(Long employeeId, LocalDate deathDate);
	
	void dismiss(Long employeeId);
	
	Optional<Employee> findById(Long id);
	
	Optional<Employee> findByRegister(String register);
	
	List<Employee> findAll(int page, int pageSize);
	
	List<Employee> findBySalaryGreaterThan(BigDecimal minSalary);
	
	List<Employee> findHiredBetween(LocalDate startDate, LocalDate endDate);
	
	Employee transferDepartment(Long employeeId, Long targetDepartmentId);
	
}
