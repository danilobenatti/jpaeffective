package com.jpaeffective.dao.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.jpaeffective.base.FilterCriteria;
import com.jpaeffective.base.SortOrder;
import com.jpaeffective.dao.EmployeeDAO;
import com.jpaeffective.dto.EmployeeSummaryDTO;
import com.jpaeffective.model.Department;
import com.jpaeffective.model.Department_;
import com.jpaeffective.model.Employee;
import com.jpaeffective.model.Employee_;
import com.jpaeffective.model.Person_;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;

public class EmployeeDAOImpl extends GenericDAOImpl<Employee, Long> implements EmployeeDAO {
	
	public EmployeeDAOImpl() {
		super(Employee.class);
	}
	
	@Override
	public Optional<Employee> findByRegister(String register) {
		if (register == null || register.isBlank()) {
			return Optional.empty();
		}
		return findByCriteria(List.of(FilterCriteria.eq(Employee_.register, register)), List.of(), 1, 0).stream()
				.findFirst();
	}
	
	@Override
	public List<Employee> findBySalaryGreaterThan(BigDecimal minSalary) {
		return findByCriteria(List.of(FilterCriteria.gt(Employee_.salary, minSalary)),
				List.of(SortOrder.desc(Employee_.salary)));
	}
	
	@Override
	public List<Employee> findBySalaryLessThan(BigDecimal maxSalary) {
		return findByCriteria(List.of(FilterCriteria.lt(Employee_.salary, maxSalary)),
				List.of(SortOrder.asc(Employee_.salary)));
	}
	
	@Override
	public List<Employee> findHiredBetween(LocalDate startDate, LocalDate endDate) {
		return findByCriteria(List.of(FilterCriteria.between(Employee_.hiringDate, startDate, endDate)),
				List.of(SortOrder.asc(Employee_.hiringDate)));
	}
	
	public List<EmployeeSummaryDTO> findSummariesByMinSalary(BigDecimal minSalary) {
		EntityManager em = getEntityManager();
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<EmployeeSummaryDTO> cq = cb.createQuery(EmployeeSummaryDTO.class);
		Root<Employee> root = cq.from(Employee.class);
		Join<Employee, Department> deptJoin = root.join(Employee_.department, JoinType.LEFT);
		
		Expression<String> fullNameExpr = cb.concat(cb.concat(root.get(Person_.firstName), " "),
				cb.coalesce(root.get(Person_.lastName), ""));
		
		cq.select(cb.construct(EmployeeSummaryDTO.class, root.get(Person_.id), fullNameExpr,
				root.get(Employee_.register), root.get(Employee_.salary), root.get(Employee_.hiringDate),
				deptJoin.get(Department_.name)));
		
		cq.where(cb.greaterThan(root.get(Employee_.salary), minSalary));
		cq.orderBy(cb.desc(root.get(Employee_.salary)));
		
		return em.createQuery(cq).getResultList();
	}
}
