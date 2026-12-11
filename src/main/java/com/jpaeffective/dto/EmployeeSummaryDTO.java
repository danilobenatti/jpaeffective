package com.jpaeffective.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Immutable read-only projection representing a summary view of an
 * {@link com.jpaeffective.model.Employee} combined with its associated
 * {@link com.jpaeffective.model.Department} name.
 * <p>
 * Designed for Criteria API constructor expressions ({@code cb.construct}) to
 * avoid loading full entity graphs and eliminate N+1 queries.
 * </p>
 *
 * @param id             the employee's unique identifier
 * @param fullName       the concatenated first and last name
 * @param register       the unique corporate registration code
 * @param salary         the current monetary compensation
 * @param hiringDate     the date the employee was hired
 * @param departmentName the assigned department name, or {@code null} if unassigned
 */
public record EmployeeSummaryDTO(Long id, String fullName, String register, BigDecimal salary, LocalDate hiringDate,
		String department) {
}
