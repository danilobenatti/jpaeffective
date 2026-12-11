package com.jpaeffective.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import com.jpaeffective.config.JpaUtils;
import com.jpaeffective.dao.impl.DepartmentDAOImpl;
import com.jpaeffective.dao.impl.EmployeeDAOImpl;
import com.jpaeffective.dto.EmployeeSummaryDTO;
import com.jpaeffective.model.Department;
import com.jpaeffective.model.Employee;
import com.jpaeffective.model.enums.Gender;

import lombok.extern.log4j.Log4j2;

@Log4j2
public class Principal {
	
	public static void main() {
		
		DepartmentDAOImpl departmentDAO = new DepartmentDAOImpl();
		EmployeeDAOImpl employeeDAO = new EmployeeDAOImpl();
		
		List<Employee> employees = JpaUtils.executeResult(_ -> {
			
			Department department = Department.builder().name("Process Engineering").code("ENG_123").build();
			departmentDAO.save(department);
			
			Employee e1 = Employee.builder().firstName("John").lastName("Smith").gender(Gender.MALE)
					.birthDate(LocalDate.of(1982, Month.JULY, 3))
					.hiringDate(LocalDate.now(ZoneId.systemDefault()).minusYears(6).minusMonths(3)).register("EMP-001")
					.salary(new BigDecimal("7500.00")).build();
			e1.addPhone('M', "+1 (305) 555-0147");
			e1.addEmails("john_smith@mail.com", "js_admin@rent.com");
			
			Employee e2 = Employee.builder().firstName("Sarah").lastName("Jenkins").gender(Gender.FEMALE)
					.birthDate(LocalDate.of(1988, Month.AUGUST, 24))
					.hiringDate(LocalDate.now(ZoneId.systemDefault()).minusYears(3).minusMonths(2)).register("EMP-002")
					.salary(new BigDecimal("4500.00")).build();
			e2.addPhones(Map.of('M', "+1 (813) 555-0155", 'W', "+1 (321) 555-0164"));
			e2.addEmail("sarah@mail.com");
			
			department.addEmployee(e1);
			department.addEmployee(e2);
			
			return employeeDAO.saveAll(List.of(e1, e2));
		});
		
		employees.forEach(log::info);
		
		JpaUtils.executeReadOnlyVoid(_ -> {
			employeeDAO.findById(11L).ifPresent(p -> {
				p.getPhones().forEach((t, n) -> log.info("phone: [{}] {}", t, n));
			});
		});
		
		List<Employee> list = JpaUtils
				.executeReadOnly(_ -> employeeDAO.findBySalaryGreaterThan(new BigDecimal("5000.00")));
		list.forEach(log::info);
		
		List<EmployeeSummaryDTO> listDTO = JpaUtils
				.executeReadOnly(_ -> employeeDAO.findSummariesByMinSalary(new BigDecimal("5000.00")));
		listDTO.forEach(log::info);
		
		JpaUtils.executeReadOnlyVoid(_ -> {
			departmentDAO.findByCode("ENG_123").flatMap(dept -> departmentDAO.findByIdWithEmployees(dept.getId()))
					.ifPresent(dept -> {
						log.info("Department loaded with JOIN FETCH: {}", dept);
						dept.getEmployees().forEach(emp -> log.info("  -> Member: {}", emp));
					});
		});
	}
	
}
