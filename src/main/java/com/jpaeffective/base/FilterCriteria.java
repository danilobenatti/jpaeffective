package com.jpaeffective.base;

import java.util.Collection;

import jakarta.persistence.metamodel.SingularAttribute;

/**
 * Type-safe representation of a dynamic query filter criterion using the JPA
 * Metamodel ({@link SingularAttribute}).
 *
 * @param <E>         the root entity type
 * @param <V>         the attribute value type
 * @param attribute   the metamodel singular attribute to filter on
 * @param operator    the comparison operator to apply
 * @param value       the primary comparison value (or {@link java.util.Collection} for {@code IN})
 * @param secondValue the upper bound value used exclusively by {@link Operator#BETWEEN}
 */
public record FilterCriteria<E, V>(SingularAttribute<E, V> attribute, Operator operator, Object value,
		Object secondValue) {
	
	public enum Operator {
		EQUALS, NOT_EQUALS, LIKE, ILIKE, // ILIKE para case-insensitive
		GREATER_THAN, GREATER_THAN_OR_EQUAL, LESS_THAN, LESS_THAN_OR_EQUAL, IN, IS_NULL, IS_NOT_NULL, BETWEEN
	}
	
	public static <E, V> FilterCriteria<E, V> of(SingularAttribute<E, V> attr, Operator op, V value) {
		return new FilterCriteria<>(attr, op, value, null);
	}
	
	public static <E, V> FilterCriteria<E, V> of(SingularAttribute<E, V> attr, Operator op, V value, V secondValue) {
		return new FilterCriteria<>(attr, op, value, secondValue);
	}
	
	// Métodos de fábrica para leitura fluida e garantia de tipagem (V)
	public static <E, V> FilterCriteria<E, V> eq(SingularAttribute<E, V> attr, V value) {
		return new FilterCriteria<>(attr, Operator.EQUALS, value, null);
	}
	
	public static <E, V> FilterCriteria<E, V> neq(SingularAttribute<E, V> attr, V value) {
		return new FilterCriteria<>(attr, Operator.NOT_EQUALS, value, null);
	}
	
	public static <E> FilterCriteria<E, String> like(SingularAttribute<E, String> attr, String pattern) {
		return new FilterCriteria<>(attr, Operator.LIKE, pattern, null);
	}
	
	public static <E> FilterCriteria<E, String> ilike(SingularAttribute<E, String> attr, String pattern) {
		return new FilterCriteria<>(attr, Operator.ILIKE, pattern, null);
	}
	
	public static <E, V extends Comparable<? super V>> FilterCriteria<E, V> gt(SingularAttribute<E, V> attr, V value) {
		return new FilterCriteria<>(attr, Operator.GREATER_THAN, value, null);
	}
	
	public static <E, V extends Comparable<? super V>> FilterCriteria<E, V> lt(SingularAttribute<E, V> attr, V value) {
		return new FilterCriteria<>(attr, Operator.LESS_THAN, value, null);
	}
	
	public static <E, V extends Comparable<? super V>> FilterCriteria<E, V> between(SingularAttribute<E, V> attr,
			V start, V end) {
		return new FilterCriteria<>(attr, Operator.BETWEEN, start, end);
	}
	
	public static <E, V> FilterCriteria<E, V> in(SingularAttribute<E, V> attr, Collection<V> values) {
		return new FilterCriteria<>(attr, Operator.IN, values, null);
	}
	
	public static <E, V> FilterCriteria<E, V> isNull(SingularAttribute<E, V> attr) {
		return new FilterCriteria<>(attr, Operator.IS_NULL, null, null);
	}
	
	public static <E, V extends Comparable<? super V>> FilterCriteria<E, V> gte(SingularAttribute<E, V> attr, V value) {
		return new FilterCriteria<>(attr, Operator.GREATER_THAN_OR_EQUAL, value, null);
	}
	
	public static <E, V extends Comparable<? super V>> FilterCriteria<E, V> lte(SingularAttribute<E, V> attr, V value) {
		return new FilterCriteria<>(attr, Operator.LESS_THAN_OR_EQUAL, value, null);
	}
	
	public static <E, V> FilterCriteria<E, V> isNotNull(SingularAttribute<E, V> attr) {
		return new FilterCriteria<>(attr, Operator.IS_NOT_NULL, null, null);
	}
	
}
