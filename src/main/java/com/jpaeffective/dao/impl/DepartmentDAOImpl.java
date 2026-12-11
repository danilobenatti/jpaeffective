package com.jpaeffective.dao.impl;

import java.util.List;
import java.util.Optional;

import com.jpaeffective.base.FilterCriteria;
import com.jpaeffective.base.FilterCriteria.Operator;
import com.jpaeffective.base.SortOrder;
import com.jpaeffective.dao.DepartmentDAO;
import com.jpaeffective.model.Department;
import com.jpaeffective.model.Department_;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;

public class DepartmentDAOImpl extends GenericDAOImpl<Department, Long> implements DepartmentDAO {
	
	public DepartmentDAOImpl() {
		super(Department.class);
	}
	
	@Override
	public Optional<Department> findByCode(String code) {
		List<Department> result = findByCriteria(
				List.of(FilterCriteria.of(Department_.code, Operator.EQUALS, code)),
				List.of(), 1, 0);
		return result.isEmpty() ? Optional.empty() : Optional.of(result.getFirst());
	}
	
	@Override
	public Optional<Department> findByIdWithEmployees(Long id) {
		EntityManager em = getEntityManager();
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Department> cq = cb.createQuery(Department.class);
		Root<Department> root = cq.from(Department.class);
		
		root.fetch(Department_.employees, JoinType.LEFT);
		
		cq.select(root).distinct(true);
		cq.where(cb.equal(root.get(Department_.id), id));
		
		try {
			return Optional.of(em.createQuery(cq).getSingleResult());
		} catch (NoResultException _) {
			return Optional.empty();
		}
	}
	
	@Override
	public List<Department> findAllActive() {
		return findByCriteria(
				List.of(FilterCriteria.eq(Department_.active, Boolean.TRUE)),
				List.of(SortOrder.asc(Department_.name)));
	}
	
}
