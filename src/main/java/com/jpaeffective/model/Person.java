package com.jpaeffective.model;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.eclipse.persistence.indirection.IndirectContainer;

import com.jpaeffective.model.converter.GenderConverter;
import com.jpaeffective.model.enums.Gender;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

/**
 * Base abstract entity representing a person in the domain model.
 * <p>
 * Mapped using {@link InheritanceType#JOINED} with a {@code CHAR(1)}
 * discriminator column ({@code person_type}). Includes optimistic locking via
 * {@link Version}, sequence-based ID generation with pre-allocation
 * ({@code allocationSize = 50}), lifecycle auditing timestamps
 * ({@code TIMESTAMPTZ}), lazy-loaded element collections for phones
 * ({@code person_phones}) and normalized emails ({@code person_emails}) with
 * database-level {@link CascadeOnDelete}, and proxy-safe
 * {@code equals}/{@code hashCode} implementations compatible with EclipseLink
 * weaving.
 * </p>
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "person_type", discriminatorType = DiscriminatorType.CHAR, columnDefinition = "char(1)")
@Table(name = "persons", schema = "public")
@SequenceGenerator(name = "person_seq_gen", schema = "public", allocationSize = 50, initialValue = 10,
	sequenceName = "person_seq")
public abstract class Person implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(generator = "person_seq_gen", strategy = GenerationType.SEQUENCE)
	private Long id;
	
	@Version
	private Long version;
	
	@Column(name = "firstname", nullable = false)
	private String firstName;
	
	@Column(name = "lastname", nullable = false)
	private String lastName;
	
	@Convert(converter = GenderConverter.class)
	@Column(name = "gender", nullable = false, columnDefinition = "char(1)")
	private Gender gender;
	
	@Column(name = "birthdate", nullable = false)
	private LocalDate birthDate;
	
	@Column(name = "deathdate")
	private LocalDate deathDate;
	
	@Builder.Default
	@Column(name = "active", nullable = false)
	private Boolean active = Boolean.TRUE;
	
	@Setter(value = AccessLevel.NONE)
	@Column(name = "createdat", columnDefinition = "timestamptz", nullable = false, updatable = false)
	private Instant createdAt;
	
	@Setter(value = AccessLevel.NONE)
	@Column(name = "updatedat", columnDefinition = "timestamptz", nullable = false)
	private Instant updatedAt;
	
	@Setter(value = AccessLevel.NONE)
	@Builder.Default
	@CascadeOnDelete
	@ElementCollection(fetch = FetchType.LAZY)
	@CollectionTable(name = "person_phones", schema = "public",
		joinColumns = @JoinColumn(name = "person_id", nullable = false, referencedColumnName = "id"))
	@MapKeyColumn(name = "phone_type", nullable = false, columnDefinition = "char(1)")
	@Column(name = "phone_number", length = 20, nullable = false)
	private Map<Character, String> phones = new HashMap<>();
	
	@Setter(value = AccessLevel.NONE)
	@Builder.Default
	@CascadeOnDelete
	@ElementCollection(fetch = FetchType.LAZY)
	@CollectionTable(name = "person_emails", schema = "public",
		joinColumns = @JoinColumn(name = "person_id", referencedColumnName = "id", nullable = false))
	@Column(name = "email", length = 150, nullable = false)
	private Set<String> emails = new HashSet<>();
	
	/**
	 * Checks whether the person is currently alive based on birth and death dates.
	 *
	 * @return {@code true} if {@code birthDate} is set and {@code deathDate} is
	 *         {@code null}; {@code false} otherwise
	 */
	@Transient
	public boolean isAlive() {
		return this.birthDate != null && this.deathDate == null;
	}
	
	/**
	 * Calculates the person's current age in full years, or their age at death if a
	 * death date is recorded.
	 *
	 * @return the age in years, or {@code null} if {@code birthDate} is not set
	 */
	@Transient
	public Integer getAge() {
		if (this.birthDate == null) {
			return null;
		}
		LocalDate endDate = (isAlive()) ? LocalDate.now(ZoneId.systemDefault()) : this.deathDate;
		return Period.between(this.birthDate, endDate).getYears();
	}
	
	/**
	 * Validates whether a given birth date is realistic (not in the future and no
	 * more than 130 years in the past).
	 *
	 * @param birthdate the birth date to validate
	 * @return {@code true} if valid; {@code false} otherwise
	 */
	public boolean isValidBirthDate(LocalDate birthdate) {
		if (birthdate == null) {
			return false;
		}
		LocalDate today = LocalDate.now(ZoneId.systemDefault());
		LocalDate minBirthDate = today.minusYears(130);
		return !birthdate.isAfter(today) && birthdate.isAfter(minBirthDate);
	}
	
	/**
	 * Validates whether a given death date falls between the person's birth date
	 * and the current date.
	 *
	 * @param deathdate the death date to validate
	 * @return {@code true} if valid; {@code false} otherwise
	 */
	public boolean isValidDeathDate(LocalDate deathdate) {
		if (deathdate == null || this.birthDate == null) {
			return false;
		}
		LocalDate today = LocalDate.now(ZoneId.systemDefault());
		return !deathdate.isAfter(today) && !deathdate.isBefore(this.birthDate);
	}
	
	/**
	 * Records the person's death date after verifying business invariants.
	 *
	 * @param deathDate the date of death to record
	 * @throws IllegalStateException    if a death date has already been recorded
	 * @throws IllegalArgumentException if {@code deathDate} is before birth date or
	 *                                  in the future
	 */
	public void registerDeath(LocalDate deathDate) {
		if (this.deathDate != null) {
			throw new IllegalStateException("Death date is already recorded for this person.");
		}
		if (!isValidDeathDate(deathDate)) {
			throw new IllegalArgumentException("Invalid death date: must be between birth date and today.");
		}
		this.deathDate = deathDate;
	}
	
	/**
	 * Records the person's death using the current system date.
	 *
	 * @throws IllegalStateException    if a death date has already been recorded
	 * @throws IllegalArgumentException if the current date is before the birth date
	 */
	public void registerDeathNow() {
		registerDeath(LocalDate.now(ZoneId.systemDefault()));
	}
	
	/**
	 * Associates a phone number with a specific phone type key for this person,
	 * replacing any existing number mapped to the same type.
	 *
	 * @param type   the character key representing the phone type (e.g.,
	 *               {@code 'M'}, {@code 'W'}, {@code 'H'})
	 * @param number the phone number string
	 * @return the previous phone number associated with {@code type}, or
	 *         {@code null} if none existed
	 * @throws NullPointerException if {@code type} or {@code number} is
	 *                              {@code null}
	 */
	public String addPhone(Character type, String number) {
		Objects.requireNonNull(type, "Type of phone must not be null.");
		Objects.requireNonNull(number, "Number of phone must not be null.");
		String typePhone = Character.toString(Character.toUpperCase(type)).trim();
		if (typePhone.isEmpty()) {
			throw new IllegalArgumentException("Phone type must not be blank.");
		}
		return this.phones.put(typePhone.charAt(0), number.trim());
	}
	
	/**
	 * Adds all entries from the provided map of phone types and numbers to this
	 * person.
	 *
	 * @param phones a map containing phone type keys and their corresponding phone
	 *               numbers
	 * @throws NullPointerException if {@code phones} is {@code null}
	 */
	public void addPhones(Map<Character, String> phones) {
		Objects.requireNonNull(phones, "Field phones must not be null.");
		phones.forEach(this::addPhone);
	}
	
	public Map<Character, String> getPhones() {
		return Collections.unmodifiableMap(this.phones);
	}
	
	/**
	 * Trims, lowercases, and adds a single email address to this person's email
	 * set.
	 *
	 * @param email the email address to add
	 * @throws NullPointerException     if {@code email} is {@code null}
	 * @throws IllegalArgumentException if {@code email} is blank after trimming
	 */
	public void addEmail(String email) {
		Objects.requireNonNull(email, "Email must not be null.");
		String formatted = clearAndFormat(email);
		if (formatted.isEmpty()) {
			throw new IllegalArgumentException("Email must not be blank.");
		}
		this.emails.add(formatted);
	}
	
	/**
	 * Filters out null or blank entries, normalizes (trims and lowercases), and
	 * adds all valid email addresses from the given collection.
	 *
	 * @param emails a collection of email addresses; ignored if {@code null}
	 */
	public void addEmails(Collection<String> emails) {
		if (emails != null) {
			emails.stream().filter(s -> s != null && !s.isBlank()).map(this::clearAndFormat).forEach(this.emails::add);
		}
	}
	
	/**
	 * Filters out null or blank entries, normalizes (trims and lowercases), and
	 * adds all valid email addresses from the given varargs array.
	 *
	 * @param emails one or more email addresses; ignored if {@code null}
	 */
	public void addEmails(String... emails) {
		if (emails != null) {
			addEmails(Arrays.asList(emails));
		}
	}
	
	/**
	 * Removes the specified email address (case-insensitively) from this person's
	 * email set.
	 *
	 * @param email the email address to remove
	 * @return {@code true} if the email was present and removed; {@code false}
	 *         otherwise
	 */
	public boolean removeEmail(String email) {
		if (email == null || email.isBlank()) {
			return false;
		}
		return this.emails.remove(clearAndFormat(email));
	}
	
	/**
	 * Returns an unmodifiable view of this person's normalized email addresses.
	 *
	 * @return an unmodifiable {@link Set} of email strings
	 */
	public Set<String> getEmails() {
		return Collections.unmodifiableSet(this.emails);
	}
	
	/**
	 * Trims leading/trailing whitespace and converts the input string to lowercase.
	 *
	 * @param str the string to normalize
	 * @return the trimmed, lowercase string
	 */
	private String clearAndFormat(String str) {
		return str.trim().toLowerCase();
	}
	
	/**
	 * Lifecycle callback executed before persisting a new {@link Person} entity.
	 * Initializes auditing timestamps, defaults {@code active} to {@code true}, and
	 * validates domain date invariants.
	 */
	@PrePersist
	private void onPrePersistPerson() {
		Instant now = Instant.now();
		this.createdAt = now;
		this.updatedAt = now;
		if (this.active == null) {
			this.active = Boolean.TRUE;
		}
		validatePersonDates();
	}
	
	/**
	 * Lifecycle callback executed before updating an existing {@link Person}
	 * entity. Refreshes the {@code updatedAt} timestamp and validates domain date
	 * invariants.
	 */
	@PreUpdate
	private void onPreUpdatePerson() {
		this.updatedAt = Instant.now();
		validatePersonDates();
	}
	
	/**
	 * Validates birth and death date constraints against business rules.
	 *
	 * @throws IllegalArgumentException if birth date or death date is invalid
	 */
	private void validatePersonDates() {
		if (!isValidBirthDate(this.birthDate)) {
			throw new IllegalArgumentException("Invalid birth date: " + this.birthDate);
		}
		if (this.deathDate != null && !isValidDeathDate(this.deathDate)) {
			throw new IllegalArgumentException("Invalid death date: " + this.deathDate);
		}
	}
	
	@Override
	public String toString() {
		return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
				.append("id", this.id)
				.append("firstname", this.firstName)
				.append("lastname", this.lastName)
				.append("gender", this.gender != null ? this.gender.getDescription() : null)
				.append("age", getAge())
				.toString();
	}
	
	@Override
	public int hashCode() {
		return getEffectiveClass(this).hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getEffectiveClass(this) != getEffectiveClass(obj)) {
			return false;
		}
		Person other = (Person) obj;
		return getId() != null && Objects.equals(getId(), other.getId());
	}
	
	/**
	 * Resolves the underlying entity class, unwrapping EclipseLink lazy-loading
	 * proxies ({@link IndirectContainer}) when necessary.
	 *
	 * @param obj the object whose effective class is to be determined
	 * @return the concrete entity {@link Class}
	 */
	private static Class<?> getEffectiveClass(Object obj) {
		if (obj instanceof IndirectContainer) {
			return obj.getClass().getSuperclass();
		}
		return obj.getClass();
	}
	
}
