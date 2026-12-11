package com.jpaeffective.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.eclipse.persistence.indirection.IndirectContainer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity representing an organizational department.
 * <p>
 * Maintains a bidirectional {@link OneToMany} association with
 * {@link Employee}, where {@code Employee} owns the foreign key
 * ({@code department_id}). Includes optimistic locking via {@link Version},
 * sequence pre-allocation ({@code allocationSize = 50}), auditing timestamps
 * ({@code TIMESTAMPTZ}), and proxy-safe {@code equals}/{@code hashCode}.
 * </p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "departments", schema = "public")
@SequenceGenerator(name = "dept_seq_gen", schema = "public", sequenceName = "department_seq", initialValue = 10,
	allocationSize = 50)
public class Department implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(generator = "dept_seq_gen", strategy = GenerationType.SEQUENCE)
	private Long id;
	
	@Version
	private Long version;
	
	@Column(nullable = false, unique = true, length = 10)
	private String code;
	
	@Column(nullable = false, length = 100)
	private String name;
	
	@Builder.Default
	@Column(nullable = false)
	private Boolean active = Boolean.TRUE;
	
	@Builder.Default
	@OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
	private List<Employee> employees = new ArrayList<>();
	
	@Column(nullable = false, updatable = false, columnDefinition = "timestamptz")
	private Instant createdAt;
	
	@Column(nullable = false, columnDefinition = "timestamptz")
	private Instant updatedAt;
	
	/**
	 * Adds an {@link Employee} to this department and synchronizes both sides of
	 * the bidirectional association.
	 *
	 * @param employee the employee to add
	 */
	public void addEmployee(Employee employee) {
		if (employee != null && !this.employees.contains(employee)) {
			this.employees.add(employee);
			employee.setDepartment(this);
		}
	}
	
	/**
	 * Removes an {@link Employee} from this department and synchronizes both sides
	 * of the bidirectional association.
	 *
	 * @param employee the employee to remove
	 */
	public void removeEmployee(Employee employee) {
		if(employee != null && this.employees.remove(employee)) {
			employee.setDepartment(null);
		}
	}
	
	@PrePersist
	private void onPrePersist() {
		Instant now = Instant.now();
		this.createdAt = now;
		this.updatedAt = now;
		if (this.active == null)
			this.active = Boolean.TRUE;
	}
	
	@PreUpdate
	private void onPreUpdate() {
		this.updatedAt = Instant.now();
	}
	
	@Override
	public String toString() {
		return new ToStringBuilder(this, ToStringStyle.DEFAULT_STYLE)
				.append("code", this.code)
				.append("department", this.name)
				.append("active", this.active).toString();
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
		Department other = (Department) obj;
		return getId() != null && Objects.equals(getId(), other.getId());
	}
	
	private static Class<?> getEffectiveClass(Object obj) {
		if (obj instanceof IndirectContainer) {
			return obj.getClass().getSuperclass();
		}
		return obj.getClass();
	}
	
}
