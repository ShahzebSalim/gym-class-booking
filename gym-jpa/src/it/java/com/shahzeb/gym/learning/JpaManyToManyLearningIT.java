package com.shahzeb.gym.learning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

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
import com.shahzeb.gym.model.Member;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

public class JpaManyToManyLearningIT {

	@ClassRule
	public static final MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"));

	private static EntityManagerFactory entityManagerFactory;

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

	@After
	public void cleanDatabase() {
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		entityManager.getTransaction().begin();
		entityManager.createNativeQuery("DELETE FROM booking").executeUpdate();
		entityManager.createQuery("DELETE FROM FitnessClass").executeUpdate();
		entityManager.createQuery("DELETE FROM Member").executeUpdate();
		entityManager.getTransaction().commit();
		entityManager.close();
	}

	@Test
	public void bookingIsSavedAsARowInTheJoinTable() {
		FitnessClass yoga = saveClassWithBookedMember();
		assertThat(countRows("booking")).isEqualTo(1);
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		FitnessClass loaded = entityManager.find(FitnessClass.class, yoga.getId());
		assertThat(loaded.getMembers()).extracting(Member::getName, Member::getEmail)
				.containsExactly(tuple("Alice", "alice@example.com"));
		entityManager.close();
	}

	@Test
	public void removingAMemberFromAClassDeletesOnlyTheBooking() {
		FitnessClass yoga = saveClassWithBookedMember();
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		entityManager.getTransaction().begin();
		entityManager.find(FitnessClass.class, yoga.getId()).getMembers().clear();
		entityManager.getTransaction().commit();
		entityManager.close();
		assertThat(countRows("booking")).isZero();
		assertThat(countRows("Member")).isEqualTo(1);
	}

	@Test
	public void deletingABookedMemberFailsBecauseOfTheJoinTableForeignKey() {
		FitnessClass yoga = saveClassWithBookedMember();
		Long aliceId = yoga.getMembers().get(0).getId();
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		entityManager.getTransaction().begin();
		entityManager.remove(entityManager.find(Member.class, aliceId));
		assertThatThrownBy(() -> entityManager.getTransaction().commit()).isInstanceOf(PersistenceException.class);
		if (entityManager.getTransaction().isActive()) {
			entityManager.getTransaction().rollback();
		}
		entityManager.close();
		assertThat(countRows("booking")).isEqualTo(1);
	}

	private FitnessClass saveClassWithBookedMember() {
		Member alice = new Member("Alice", "alice@example.com");
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		yoga.getMembers().add(alice);
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		entityManager.getTransaction().begin();
		entityManager.persist(alice);
		entityManager.persist(yoga);
		entityManager.getTransaction().commit();
		entityManager.close();
		return yoga;
	}

	private long countRows(String table) {
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		long count = ((Number) entityManager.createNativeQuery("SELECT COUNT(*) FROM " + table).getSingleResult())
				.longValue();
		entityManager.close();
		return count;
	}
}