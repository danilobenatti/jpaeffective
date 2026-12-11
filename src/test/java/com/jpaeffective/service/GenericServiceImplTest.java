package com.jpaeffective.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jpaeffective.config.JpaUtils;
import com.jpaeffective.dao.GenericDAO;
import com.jpaeffective.service.impl.GenericServiceImpl;

import jakarta.persistence.EntityManager;

@ExtendWith(MockitoExtension.class)
class GenericServiceImplTest {
	
	@Mock
	private GenericDAO<String, Long> genericDAO;
	
	@Mock
	private EntityManager entityManager;
	
	@Mock
	private MockedStatic<JpaUtils> jpaUtilsMock;
	
	private GenericServiceImpl<String, Long, GenericDAO<String, Long>> genericService;
	
	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		jpaUtilsMock.when(() -> JpaUtils.execute(any(Consumer.class))).thenAnswer(inv -> {
			((Consumer<EntityManager>) inv.getArgument(0)).accept(entityManager);
			return null;
		});
		jpaUtilsMock.when(() -> JpaUtils.executeResult(any(Function.class)))
				.thenAnswer(inv -> ((Function<EntityManager, Object>) inv.getArgument(0)).apply(entityManager));
		jpaUtilsMock.when(() -> JpaUtils.executeReadOnly(any(Function.class)))
				.thenAnswer(inv -> ((Function<EntityManager, Object>) inv.getArgument(0)).apply(entityManager));
		
		genericService = new GenericServiceImpl<>(genericDAO) {
		};
	}
	
	@Test
	@DisplayName("Deve delegar save() dentro de JpaUtils.executeResult")
	void shouldSaveWithinTransaction() {
		when(genericDAO.save("Entity")).thenReturn("Entity");
		
		String result = genericService.save("Entity");
		
		assertEquals("Entity", result);
		verify(genericDAO).save("Entity");
		jpaUtilsMock.verify(() -> JpaUtils.executeResult(any()));
	}
	
	@Test
	@DisplayName("Deve delegar findById() e findAll() dentro de JpaUtils.executeReadOnly")
	void shouldQueryWithinReadOnlyContext() {
		when(genericDAO.findById(1L)).thenReturn(Optional.of("Item1"));
		when(genericDAO.findAll(Integer.MAX_VALUE, 0)).thenReturn(List.of("Item1", "Item2"));
		
		assertEquals("Item1", genericService.findById(1L).orElseThrow());
		assertEquals(2, genericService.findAll().size());
		jpaUtilsMock.verify(() -> JpaUtils.executeReadOnly(any()), times(2));
	}
	
	@Test
	@DisplayName("Deve delegar deleteById() dentro de JpaUtils.execute")
	void shouldDeleteWithinTransaction() {
		genericService.deleteById(1L);
		
		verify(genericDAO).deleteById(1L);
		jpaUtilsMock.verify(() -> JpaUtils.execute(any()));
	}
	
}
