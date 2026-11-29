package com.shahzeb.gym.learning;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.shahzeb.gym.model.FitnessClass;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaTransactionLearningTest {

	@ClassRule
	public static final MySQLContainer<?> mysql =
		new MySQLContainer<>(DockerImageName.parse("mysql:8.0"));

	private static EntityManagerFactory emf;

	@BeforeClass
	public static void createEntityManagerFactory() {
		Map<String, String> props = new HashMap<>();
		props.put("jakarta.persistence.jdbc.url", mysql.getJdbcUrl());
		props.put("jakarta.persistence.jdbc.user", mysql.getUsername());
		props.put("jakarta.persistence.jdbc.password", mysql.getPassword());
		emf = Persistence.createEntityManagerFactory("gym", props);
	}

	@AfterClass
	public static void closeEntityManagerFactory() {
		emf.close();
	}

	@After
	public void cleanDatabase() {
		EntityManager em = emf.createEntityManager();
		em.getTransaction().begin();
		em.createQuery("DELETE FROM FitnessClass").executeUpdate();
		em.getTransaction().commit();
		em.close();
	}

	@Test
	public void committedEntityIsVisibleFromAnotherEntityManager() {
		EntityManager em = emf.createEntityManager();
		em.getTransaction().begin();
		em.persist(new FitnessClass("Spinning", 10));
		em.getTransaction().commit();
		em.close();

		assertThat(countFitnessClasses()).isEqualTo(1);
	}

	@Test
	public void rolledBackEntityIsNotSaved() {
		EntityManager em = emf.createEntityManager();
		em.getTransaction().begin();
		em.persist(new FitnessClass("Yoga", 5));
		em.getTransaction().rollback();
		em.close();

		assertThat(countFitnessClasses()).isZero();
	}

	private long countFitnessClasses() {
		EntityManager em = emf.createEntityManager();
		long count = em
			.createQuery("SELECT COUNT(f) FROM FitnessClass f", Long.class)
			.getSingleResult();
		em.close();
		return count;
	}
}
