package com.jpaeffective.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.jpaeffective.config.JpaUtils;
import com.jpaeffective.dao.DepartmentDAO;
import com.jpaeffective.dao.EmployeeDAO;
import com.jpaeffective.dao.impl.DepartmentDAOImpl;
import com.jpaeffective.model.Department;
import com.jpaeffective.model.Employee;
import com.jpaeffective.service.EmployeeService;

public class EmployeeServiceImpl implements EmployeeService {
	
	private static final int MINIMUM_HIRING_AGE = 18;
	
	private final EmployeeDAO employeeDAO;
	
	private final DepartmentDAO departmentDAO;
	
	public EmployeeServiceImpl(EmployeeDAO employeeDAO) {
		this(employeeDAO, new DepartmentDAOImpl());
	}
	
	public EmployeeServiceImpl(EmployeeDAO employeeDAO, DepartmentDAO departmentDAO) {
		this.employeeDAO = Objects.requireNonNull(employeeDAO, "EmployeeDAO must not be null.");
		this.departmentDAO = Objects.requireNonNull(departmentDAO, "DepartmentDAO must not be null.");
	}
	
	@Override
	public Employee hire(Employee employee) {
		Objects.requireNonNull(employee, "Employee must not be null.");
		validateHiringRules(employee);
		
		return JpaUtils.executeResult(_ -> {
			if (employee.getId() != null) {
				throw new IllegalArgumentException("New employee must not have an ID assigned.");
			}
			if (employeeDAO.findByRegister(employee.getRegister()).isPresent()) {
				throw new IllegalStateException("Register already in use: " + employee.getRegister());
			}
			return employeeDAO.save(employee);
		});
	}
	
	@Override
	public Employee update(Employee employee) {
		Objects.requireNonNull(employee, "Employee must not be null.");
		if (employee.getId() == null) {
			throw new IllegalArgumentException("Employee ID is required for update.");
		}
		validateHiringRules(employee);
		
		return JpaUtils.executeResult(_ -> {
			Employee existing = employeeDAO.findById(employee.getId())
					.orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employee.getId()));
			if (existing.getRegister().equals(employee.getRegister())) {
				employeeDAO.findByRegister(employee.getRegister()).ifPresent(other -> {
					if (other.getId().equals(employee.getId())) {
						throw new IllegalStateException(
								"Register already assigned to another employee: " + employee.getRegister());
					}
				});
			}
			return employeeDAO.save(employee);
		});
	}
	
	@Override
	public Employee applySalaryRaise(Long employeeId, BigDecimal percentage) {
		Objects.requireNonNull(employeeId, "Employee ID must not be null.");
		Objects.requireNonNull(percentage, "Raise percentage must not be null.");
		if (percentage.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Raise percentage must be greater than zero.");
		}
		
		return JpaUtils.executeResult(_ -> {
			Employee employee = employeeDAO.findById(employeeId)
					.orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));
			if (!employee.isAlive()) {
				throw new IllegalArgumentException("Cannot apply salary raise to a deceased employee.");
			}
			BigDecimal currentSalary = Objects.requireNonNullElse(employee.getSalary(), BigDecimal.ZERO);
			BigDecimal increase = currentSalary.multiply(percentage.movePointLeft(2));
			BigDecimal newSalary = currentSalary.add(increase).setScale(2, RoundingMode.HALF_EVEN);
			
			employee.setSalary(newSalary);
			return employeeDAO.save(employee);
		});
	}
	
	@Override
	public void registerEmployeeDeath(Long employeeId, LocalDate deathDate) {
		Objects.requireNonNull(employeeId, "Employee ID must not be null.");
		
		JpaUtils.execute(_ -> {
			Employee employee = employeeDAO.findById(employeeId)
					.orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));
			employee.registerDeath(deathDate);
			employeeDAO.save(employee);
		});
	}
	
	@Override
	public void dismiss(Long employeeId) {
		Objects.requireNonNull(employeeId, "Employee ID must not be null.");
		
		JpaUtils.execute(_ -> {
			if (employeeDAO.existsById(employeeId)) {
				throw new IllegalArgumentException("Employee not found with ID: " + employeeId);
			}
			employeeDAO.deleteById(employeeId);
		});
	}
	
	@Override
	public Optional<Employee> findById(Long id) {
		if (id == null) {
			return Optional.empty();
		}
		return JpaUtils.executeReadOnly(_ -> employeeDAO.findById(id));
	}
	
	@Override
	public Optional<Employee> findByRegister(String register) {
		if (register == null || register.isBlank()) {
			return Optional.empty();
		}
		return Optional.empty();
	}
	
	@Override
	public List<Employee> findAll(int page, int pageSize) {
		int validPage = Math.max(page, 0);
		int validSize = (pageSize > 0) ? pageSize : 20;
		int offset = validPage * validSize;
		
		return JpaUtils.executeReadOnly(_ -> employeeDAO.findAll(validSize, offset));
	}
	
	@Override
	public List<Employee> findBySalaryGreaterThan(BigDecimal minSalary) {
		Objects.requireNonNull(minSalary, "Minimum salary must not be null.");
		return JpaUtils.executeReadOnly(_ -> employeeDAO.findBySalaryGreaterThan(minSalary));
	}
	
	@Override
	public List<Employee> findHiredBetween(LocalDate startDate, LocalDate endDate) {
		Objects.requireNonNull(startDate, "Start date must not be null.");
		Objects.requireNonNull(endDate, "End date must not be null.");
		if (startDate.isAfter(endDate)) {
			throw new IllegalArgumentException("Start date cannot be after end date.");
		}
		return JpaUtils.executeReadOnly(_ -> employeeDAO.findHiredBetween(startDate, endDate));
	}
	
	private void validateHiringRules(Employee employee) {
		if (employee.getRegister() == null || employee.getRegister().isBlank()) {
			throw new IllegalArgumentException("Employee register is required.");
		}
		if (employee.getBirthDate() == null || !employee.isValidBirthDate(employee.getBirthDate())) {
			throw new IllegalArgumentException("Invalid birth date.");
		}
		if (employee.getHiringDate() == null) {
			throw new IllegalArgumentException("Hiring date is required.");
		}
		if (employee.getHiringDate().isAfter(LocalDate.now(ZoneId.systemDefault()))) {
			throw new IllegalArgumentException("Hiring date cannot be in the future.");
		}
		
		int ageAtHiring = Period.between(employee.getBirthDate(), employee.getHiringDate()).getYears();
		if (ageAtHiring < MINIMUM_HIRING_AGE) {
			throw new IllegalArgumentException(
					"Employee must be at least " + MINIMUM_HIRING_AGE + " years old at hiring date.");
		}
		
		if (employee.getSalary() != null && employee.getSalary().compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Salary cannot be negative.");
		}
		
	}
	
	@Override
	public Employee transferDepartment(Long employeeId, Long targetDepartmentId) {
		Objects.requireNonNull(employeeId, "Employee ID must not be null.");
		Objects.requireNonNull(targetDepartmentId, "Target department ID must not be null.");
		
		return JpaUtils.executeResult(_ -> {
			Employee employee = employeeDAO.findById(employeeId)
					.orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));
			
			Department targetDept = departmentDAO.findById(targetDepartmentId).orElseThrow(
					() -> new IllegalArgumentException("Department not found with ID: " + targetDepartmentId));
			
			if (Boolean.FALSE.equals(targetDept.getActive())) {
				throw new IllegalStateException(
						"Cannot transfer employee to an inactive department: " + targetDept.getCode());
			}
			
			// Se já pertence a outro departamento, remove do antigo antes de adicionar no
			// novo
			Department currentDept = employee.getDepartment();
			if (currentDept != null && !currentDept.equals(targetDept)) {
				currentDept.removeEmployee(employee);
			}
			
			targetDept.addEmployee(employee);
			return employeeDAO.save(employee);
		});
	}
	
}
