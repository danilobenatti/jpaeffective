package com.jpaeffective.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

/**
 * Concrete entity representing an employee, extending {@link Person} via
 * {@code JOINED} inheritance strategy ({@code DiscriminatorValue = "E"}).
 * <p>
 * Stores employment-specific attributes such as hiring date, unique corporate
 * registration code, and monetary compensation, enforcing business invariants
 * prior to persistence and updates.
 * </p>
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@DiscriminatorValue(value = "E")
@Table(name = "employees", schema = "public")
public class Employee extends Person {
	
	private static final long serialVersionUID = 1L;
	
	@Column(name = "hiringdate", nullable = false)
	private LocalDate hiringDate;
	
	@Column(name = "register", nullable = false, unique = true, length = 20)
	private String register;
	
	@Column(name = "salary", nullable = false, precision = 18, scale = 2)
	private BigDecimal salary;
	
	@ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
	@JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_employees_department_id"))
	private Department department;
	
	/**
	 * Lifecycle callback executed before persisting or updating an
	 * {@link Employee}. Ensures employment invariants such as non-negative salary
	 * and a hiring date not preceding the employee's birth date.
	 *
	 * @throws IllegalArgumentException if business invariants are violated
	 */
	@PrePersist
	@PreUpdate
	private void validateEmployeeData() {
		if (this.hiringDate == null) {
			throw new IllegalArgumentException("Hiring date must not be null.");
		}
		if (getBirthDate() != null && this.hiringDate.isBefore(getBirthDate())) {
			throw new IllegalArgumentException("Hiring date (" + this.hiringDate
					+ ") cannot be earlier than birth date (" + getBirthDate() + ").");
		}
		if (this.salary == null || this.salary.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Salary must not be null or negative.");
		}
	}
	
	@Override
	public String toString() {
		return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
				.appendSuper(super.toString())
				.append("hiringDate", this.hiringDate)
				.append("register", this.register)
				.append("salary", this.salary)
				.append("department", this.department != null ? this.department.getName() : null)
				.toString();
	}
}
