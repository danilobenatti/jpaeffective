package com.jpaeffective.service.impl;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.jpaeffective.base.FilterCriteria;
import com.jpaeffective.base.SortOrder;
import com.jpaeffective.config.JpaUtils;
import com.jpaeffective.dao.GenericDAO;
import com.jpaeffective.service.GenericService;

public abstract class GenericServiceImpl<E, I, D extends GenericDAO<E, I>> implements GenericService<E, I> {
	
	protected final D dao;
	
	protected GenericServiceImpl(D dao) {
		this.dao = Objects.requireNonNull(dao, "DAO must not be null.");
	}
	
	@Override
	public E save(E entity) {
		Objects.requireNonNull(entity, "Entity must not be null.");
		return JpaUtils.executeResult(_ -> dao.save(entity));
	}
	
	@Override
	public List<E> saveAll(Collection<E> entities) {
		Objects.requireNonNull(entities, "Entities collection must not be null.");
		return JpaUtils.executeResult(_ -> dao.saveAll(entities));
	}
	
	@Override
	public void delete(E entity) {
		Objects.requireNonNull(entity, "Entity must not be null.");
		JpaUtils.execute(_ -> dao.delete(entity));
	}
	
	@Override
	public void deleteById(I id) {
		Objects.requireNonNull(id, "ID must not be null.");
		JpaUtils.execute(_ -> dao.deleteById(id));
	}
	
	@Override
	public Optional<E> findById(I id) {
		Objects.requireNonNull(id, "ID must not be null.");
		return JpaUtils.executeReadOnly(_ -> dao.findById(id));
	}
	
	@Override
	public List<E> findAll(int maxResult, int startPosition) {
		return JpaUtils.executeReadOnly(_ -> dao.findAll(maxResult, startPosition));
	}
	
	@Override
	public boolean existsById(I id) {
		Objects.requireNonNull(id, "ID must not be null.");
		return JpaUtils.executeReadOnly(_ -> dao.existsById(id));
	}
	
	@Override
	public Long count(List<FilterCriteria<E, ?>> filters) {
		return JpaUtils.executeReadOnly(_ -> dao.count(filters));
	}
	
	@Override
	public List<E> findByCriteria(List<FilterCriteria<E, ?>> filters, List<SortOrder<E>> sorts, int maxResult,
			int startPosition) {
		return JpaUtils.executeReadOnly(_ -> dao.findByCriteria(filters, sorts, maxResult, startPosition));
	}
	
}
