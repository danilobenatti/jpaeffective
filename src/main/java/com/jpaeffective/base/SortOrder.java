package com.jpaeffective.base;

import jakarta.persistence.metamodel.SingularAttribute;

/**
 * Type-safe sorting specification for JPA Criteria queries.
 *
 * @param <E>       the root entity type
 * @param attribute the metamodel singular attribute to sort by
 * @param direction the sorting direction ({@link SortDirection#ASC} or {@link SortDirection#DESC})
 */
public record SortOrder<E>(SingularAttribute<E, ?> attribute, SortDirection direction) {
	
	public enum SortDirection {
		ASC, DESC
	}
	
	public static <T> SortOrder<T> asc(SingularAttribute<T, ?> attribute) {
		return new SortOrder<>(attribute, SortDirection.ASC);
	}
	
	public static <T> SortOrder<T> desc(SingularAttribute<T, ?> attribute) {
		return new SortOrder<>(attribute, SortDirection.DESC);
	}
	
}
