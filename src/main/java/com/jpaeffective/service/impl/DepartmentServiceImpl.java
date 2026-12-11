package com.jpaeffective.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.jpaeffective.config.JpaUtils;
import com.jpaeffective.dao.DepartmentDAO;
import com.jpaeffective.dao.impl.DepartmentDAOImpl;
import com.jpaeffective.model.Department;
import com.jpaeffective.service.DepartmentService;

/**
 * Transactional service implementation for {@link Department} entities.
 */
public class DepartmentServiceImpl extends GenericServiceImpl<Department, Long, DepartmentDAO>
		implements DepartmentService {
	
	public DepartmentServiceImpl() {
		this(new DepartmentDAOImpl());
	}
	
	public DepartmentServiceImpl(DepartmentDAO departmentDAO) {
		super(departmentDAO);
	}
	
	@Override
	public Department save(Department department) {
		Objects.requireNonNull(department, "Department must not be null.");
		if (department.getCode() == null || department.getCode().isBlank()) {
			throw new IllegalArgumentException("Department code must not be blank.");
		}
		if (department.getName() == null || department.getName().isBlank()) {
			throw new IllegalArgumentException("Department name must not be blank.");
		}
		department.setCode(department.getCode().trim().toUpperCase());
		department.setName(department.getName().trim());
		return super.save(department);
	}
	
	@Override
	public Optional<Department> findByCode(String code) {
		if (code == null || code.isBlank()) {
			return Optional.empty();
		}
		return JpaUtils.executeReadOnly(_ -> dao.findByCode(code.trim().toUpperCase()));
	}
	
	@Override
	public Optional<Department> findByIdWithEmployees(Long id) {
		Objects.requireNonNull(id, "Department ID must not be null.");
		return JpaUtils.executeReadOnly(_ -> dao.findByIdWithEmployees(id));
	}
	
	@Override
	public List<Department> findAllActive() {
		return JpaUtils.executeReadOnly(_ -> dao.findAllActive());
	}
	
	@Override
	public Department deactivate(Long departmentId) {
		Objects.requireNonNull(departmentId, "Department ID must not be null.");
		return JpaUtils.executeResult(_ -> {
			Department dept = dao.findByIdWithEmployees(departmentId)
					.orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + departmentId));
			
			boolean hasActiveEmployees = dept.getEmployees().stream()
					.anyMatch(emp -> Boolean.TRUE.equals(emp.getActive()));
			if (hasActiveEmployees) {
				throw new IllegalStateException("Cannot deactivate department with active employees: " + dept.getCode());
			}
			
			dept.setActive(Boolean.FALSE);
			return dao.save(dept);
		});
	}
	
}
