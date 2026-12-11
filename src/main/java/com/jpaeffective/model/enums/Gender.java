package com.jpaeffective.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumeration representing biological or self-identified gender mapped to a
 * single-character database code.
 */
@Getter
@AllArgsConstructor
public enum Gender {
	
	MALE("M", "Masculine"), FEMALE("F", "Feminine"), OTHER("O", "Other");
	
	private final String symbol;
	private final String description;
	
	public static Gender fromSymbol(String symbol) {
		if (symbol == null || symbol.isBlank()) {
			return null;
		}
		for (Gender gender : Gender.values()) {
			if (gender.symbol.equalsIgnoreCase(symbol.trim())) {
				return gender;
			}
		}
		throw new IllegalArgumentException("Invalid gender: " + symbol);
	}
	
}
