package com.jpaeffective.dao;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.jpaeffective.base.FilterCriteria;
import com.jpaeffective.base.SortOrder;

/**
 * Generic interface for data access operations (DAO).
 * 
 * @param <E> The entity type.
 * @param <I> The type of the entity's unique identifier (primary key).
 */
public interface GenericDAO<E, I> {
	
	E save(E entity);
	
	List<E> saveAll(Collection<E> entities);
	
	void delete(E entity);
	
	void deleteById(I id);
	
	Optional<E> findById(I id);
	
	List<E> findAll(int maxResult, int startPosition);
	
	boolean existsById(I id);
	
	Long count(List<FilterCriteria<E, ?>> filters);
	
	/**
	 * Advanced, paginated, and sorted queries with full type safety.
	 */
	List<E> findByCriteria(List<FilterCriteria<E, ?>> filters, List<SortOrder<E>> sorts, int maxResult,
			int startPosition);
	
	default List<E> findByCriteria(List<FilterCriteria<E, ?>> filters, List<SortOrder<E>> sorts) {
		return this.findByCriteria(filters, sorts, Integer.MAX_VALUE, 0);
	}
	
}
