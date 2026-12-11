package com.jpaeffective.dao;

import java.util.List;
import java.util.Optional;

import com.jpaeffective.model.Department;

public interface DepartmentDAO extends GenericDAO<Department, Long>{
	
	Optional<Department> findByCode(String code);

	Optional<Department> findByIdWithEmployees(Long id);

	List<Department> findAllActive();

}
