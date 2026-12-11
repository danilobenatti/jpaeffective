package com.jpaeffective.service;

import java.util.List;
import java.util.Optional;

import com.jpaeffective.model.Department;

public interface DepartmentService extends GenericService<Department, Long> {
	
	Department save(Department department);
	
	Optional<Department> findByCode(String code);
	
	Optional<Department> findByIdWithEmployees(Long id);
	
	List<Department> findAllActive();
	
	Department deactivate(Long departmentId);
	
}
