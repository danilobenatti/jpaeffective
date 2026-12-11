package com.jpaeffective.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.jpaeffective.base.FilterCriteria;
import com.jpaeffective.base.SortOrder;

public interface GenericService<E, I> {
	
	E save(E entity);
	
	List<E> saveAll(Collection<E> entities);
	
	void delete(E entity);
	
	void deleteById(I id);
	
	Optional<E> findById(I id);
	
	List<E> findAll(int maxResult, int startPosition);
	
	default List<E> findAll() {
		return findAll(Integer.MAX_VALUE, 0);
	}
	
	boolean existsById(I id);
	
	Long count(List<FilterCriteria<E, ?>> filters);
	
	List<E> findByCriteria(List<FilterCriteria<E, ?>> filters, List<SortOrder<E>> sorts, int maxResult,
			int startPosition);
	
	default List<E> findByCriteria(List<FilterCriteria<E, ?>> filters, List<SortOrder<E>> sorts) {
		return findByCriteria(filters, sorts, Integer.MAX_VALUE, 0);
	}
	
}
