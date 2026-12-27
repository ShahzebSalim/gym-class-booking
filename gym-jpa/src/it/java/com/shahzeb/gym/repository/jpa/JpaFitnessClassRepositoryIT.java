package com.shahzeb.gym.repository.jpa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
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

public class JpaFitnessClassRepositoryIT {

	@ClassRule
	public static final MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"));

	private static EntityManagerFactory entityManagerFactory;

	private EntityManager entityManager;
	private JpaFitnessClassRepository fitnessClassRepository;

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
		entityManager = entityManagerFactory.createEntityManager();
		entityManager.getTransaction().begin();
		entityManager.createQuery("DELETE FROM FitnessClass").executeUpdate();
		entityManager.getTransaction().commit();
		fitnessClassRepository = new JpaFitnessClassRepository(entityManager);
	}

	@After
	public void closeEntityManager() {
		entityManager.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(fitnessClassRepository.findAll()).isEmpty();
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		FitnessClass yoga = addTestFitnessClassToDatabase("Yoga", 10);
		FitnessClass spinning = addTestFitnessClassToDatabase("Spinning", 20);
		assertThat(fitnessClassRepository.findAll()).containsExactly(yoga, spinning);
	}

	@Test
	public void testFindByIdNotFound() {
		entityManager.getTransaction().begin();
		assertThat(fitnessClassRepository.findById(1L)).isNull();
		entityManager.getTransaction().commit();
	}

	@Test
	public void testFindByIdFound() {
		addTestFitnessClassToDatabase("Yoga", 10);
		FitnessClass spinning = addTestFitnessClassToDatabase("Spinning", 20);
		entityManager.getTransaction().begin();
		assertThat(fitnessClassRepository.findById(spinning.getId())).isSameAs(spinning);
		entityManager.getTransaction().commit();
	}

	@Test
	public void testSave() {
		FitnessClass fitnessClass = new FitnessClass("Pilates", 15);
		entityManager.getTransaction().begin();
		fitnessClassRepository.save(fitnessClass);
		entityManager.getTransaction().commit();
		assertThat(readAllFitnessClassesFromDatabase())
				.extracting(FitnessClass::getName, FitnessClass::getCapacity)
				.containsExactly(tuple("Pilates", 15));
	}

	@Test
	public void testDelete() {
		FitnessClass fitnessClass = addTestFitnessClassToDatabase("Pilates", 15);
		entityManager.clear();
		entityManager.getTransaction().begin();
		fitnessClassRepository.delete(fitnessClass);
		entityManager.getTransaction().commit();
		assertThat(readAllFitnessClassesFromDatabase()).isEmpty();
	}

	private FitnessClass addTestFitnessClassToDatabase(String name, int capacity) {
		FitnessClass fitnessClass = new FitnessClass(name, capacity);
		entityManager.getTransaction().begin();
		entityManager.persist(fitnessClass);
		entityManager.getTransaction().commit();
		return fitnessClass;
	}

	private List<FitnessClass> readAllFitnessClassesFromDatabase() {
		EntityManager otherEntityManager = entityManagerFactory.createEntityManager();
		List<FitnessClass> fitnessClasses = otherEntityManager
				.createQuery("SELECT f FROM FitnessClass f", FitnessClass.class).getResultList();
		otherEntityManager.close();
		return fitnessClasses;
	}
}