package com.shahzeb.gym.transaction.jpa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.shahzeb.gym.model.FitnessClass;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaTransactionManagerIT {

	@ClassRule
	public static final MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"));

	private static EntityManagerFactory entityManagerFactory;

	private JpaTransactionManager transactionManager;

	@BeforeClass
	public static void setupEntityManagerFactory() {
		Map<String, String> properties = new HashMap<>();
		properties.put("jakarta.persistence.jdbc.url", mysql.getJdbcUrl());
		properties.put("jakarta.persistence.jdbc.user", mysql.getUsername());
		properties.put("jakarta.persistence.jdbc.password", mysql.getPassword());
		entityManagerFactory = Persistence.createEntityManagerFactory("gym", properties);
	}

	@AfterClass
	public static void closeEntityManagerFactory() {
		entityManagerFactory.close();
	}

	@Before
	public void setup() {
		deleteAllFitnessClasses();
		transactionManager = new JpaTransactionManager(entityManagerFactory);
	}

	@Test
	public void testDoInTransactionCommitsTheChanges() {
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.save(new FitnessClass("Yoga", 10));
			return null;
		});
		assertThat(readAllFitnessClassesFromDatabase()).extracting(FitnessClass::getName).containsExactly("Yoga");
	}

	@Test
	public void testDoInTransactionReturnsTheResultOfTheCode() {
		addTestFitnessClassToDatabase("Yoga", 10);
		List<FitnessClass> result = transactionManager
				.doInTransaction((memberRepository, fitnessClassRepository) -> fitnessClassRepository.findAll());
		assertThat(result).extracting(FitnessClass::getName).containsExactly("Yoga");
	}

	@Test
	public void testDoInTransactionRollsBackAndRethrowsWhenTheCodeFails() {
		RuntimeException exception = new RuntimeException("Booking failed");
		assertThatThrownBy(() -> transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.save(new FitnessClass("Yoga", 10));
			throw exception;
		})).isSameAs(exception);
		assertThat(readAllFitnessClassesFromDatabase()).isEmpty();
		deleteAllFitnessClasses();
	}

	private void deleteAllFitnessClasses() {
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		entityManager.getTransaction().begin();
		entityManager.createQuery("DELETE FROM FitnessClass").executeUpdate();
		entityManager.getTransaction().commit();
		entityManager.close();
	}

	private void addTestFitnessClassToDatabase(String name, int capacity) {
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		entityManager.getTransaction().begin();
		entityManager.persist(new FitnessClass(name, capacity));
		entityManager.getTransaction().commit();
		entityManager.close();
	}

	private List<FitnessClass> readAllFitnessClassesFromDatabase() {
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		List<FitnessClass> fitnessClasses = entityManager
				.createQuery("SELECT f FROM FitnessClass f", FitnessClass.class).getResultList();
		entityManager.close();
		return fitnessClasses;
	}
}