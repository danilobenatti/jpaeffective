package com.jpaeffective.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.jpaeffective.model.enums.Gender;

class DomainModelTest {
	
	@Test
	@DisplayName(value = "Deve normalizar emails (trim e lowercase) e impedir duplicatas")
	void shouldNormalizeAndDeduplicateEmails() {
		Employee emp = createValidEmployee("EMP-901");
		emp.addEmails("  John.Doe@MAIL.COM ", "john.doe@mail.com", "  ", null);
		
		assertEquals(1, emp.getEmails().size());
		assertTrue(emp.getEmails().contains("john.doe@mail.com"));
		Set<String> emails = emp.getEmails();
		assertThrows(UnsupportedOperationException.class, () -> emails.add("hack@mail.com"));
	}
	
	@Test
	@DisplayName("Deve normalizar chave de telefone para maiúscula e proteger mapa contra mutação externa")
	void shouldNormalizePhoneTypeAndReturnUnmodifiableMap() {
		Employee emp = createValidEmployee("EMP-902");
		emp.addPhone('m', " +55 19 99999-0000 ");
		
		assertEquals("+55 19 99999-0000", emp.getPhones().get('M'));
		Map<Character, String> phones = emp.getPhones();
		assertThrows(UnsupportedOperationException.class, () -> phones.put('W', "123"));
	}
	
	@Test
	@DisplayName("Deve sincronizar ambos os lados do relacionamento bidirecional Department <-> Employee")
	void shouldSynchronizeBidirectionalDepartmentRelationship() {
		Department dept = Department.builder().code("ENG").name("Engineering").build();
		Employee emp = createValidEmployee("EMP-903");
		
		dept.addEmployee(emp);
		assertEquals(dept, emp.getDepartment());
		assertTrue(dept.getEmployees().contains(emp));
		
		dept.removeEmployee(emp);
		assertNull(emp.getDepartment());
		assertFalse(dept.getEmployees().contains(emp));
	}
	
	@Test
	@DisplayName("Deve validar contrato de equals e hashCode baseado em ID")
	void shouldRespectEqualsAndHashCodeContract() {
		Employee e1 = createValidEmployee("EMP-904");
		Employee e2 = createValidEmployee("EMP-905");
		
		// Entidades transientes (id == null) nunca são iguais entre si
		assertNotEquals(e1, e2);
		
		e1.setId(100L);
		e2.setId(100L);
		assertEquals(e1, e2);
		assertEquals(e1.hashCode(), e2.hashCode());
	}
	
	private Employee createValidEmployee(String register) {
		return Employee.builder()
				.firstName("Jane")
				.lastName("Doe")
				.gender(Gender.FEMALE)
				.birthDate(LocalDate.of(1990, 5, 15))
				.hiringDate(LocalDate.of(2020, 1, 10))
				.register(register)
				.salary(new BigDecimal("5000.00")).build();
	}
	
}
