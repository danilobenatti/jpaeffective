package com.jpaeffective.model.converter;

import com.jpaeffective.model.enums.Gender;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA {@link AttributeConverter} that automatically translates {@link Gender}
 * enum constants to their single-character {@link String} database codes and
 * vice versa.
 */
@Converter
public class GenderConverter implements AttributeConverter<Gender, String> {
	
	@Override
	public String convertToDatabaseColumn(Gender gender) {
		return (gender != null) ? gender.getSymbol() : null;
	}
	
	@Override
	public Gender convertToEntityAttribute(String symbol) {
		return Gender.fromSymbol(symbol);
	}
	
}
