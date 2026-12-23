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

import com.shahzeb.gym.model.Member;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaMemberRepositoryIT {

	@ClassRule
	public static final MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"));

	private static EntityManagerFactory entityManagerFactory;

	private EntityManager entityManager;
	private JpaMemberRepository memberRepository;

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
		entityManager.createQuery("DELETE FROM Member").executeUpdate();
		entityManager.getTransaction().commit();
		memberRepository = new JpaMemberRepository(entityManager);
	}

	@After
	public void closeEntityManager() {
		entityManager.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(memberRepository.findAll()).isEmpty();
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		Member alice = addTestMemberToDatabase("Alice", "alice@example.com");
		Member bob = addTestMemberToDatabase("Bob", "bob@example.com");
		assertThat(memberRepository.findAll()).containsExactly(alice, bob);
	}

	@Test
	public void testFindByIdNotFound() {
		assertThat(memberRepository.findById(1L)).isNull();
	}

	@Test
	public void testFindByIdFound() {
		addTestMemberToDatabase("Alice", "alice@example.com");
		Member bob = addTestMemberToDatabase("Bob", "bob@example.com");
		assertThat(memberRepository.findById(bob.getId())).isSameAs(bob);
	}

	@Test
	public void testSave() {
		Member member = new Member("Carol", "carol@example.com");
		entityManager.getTransaction().begin();
		memberRepository.save(member);
		entityManager.getTransaction().commit();
		assertThat(readAllMembersFromDatabase())
				.extracting(Member::getName, Member::getEmail)
				.containsExactly(tuple("Carol", "carol@example.com"));
	}

	@Test
	public void testDelete() {
		Member member = addTestMemberToDatabase("Carol", "carol@example.com");
		entityManager.clear();
		entityManager.getTransaction().begin();
		memberRepository.delete(member);
		entityManager.getTransaction().commit();
		assertThat(readAllMembersFromDatabase()).isEmpty();
	}

	private Member addTestMemberToDatabase(String name, String email) {
		Member member = new Member(name, email);
		entityManager.getTransaction().begin();
		entityManager.persist(member);
		entityManager.getTransaction().commit();
		return member;
	}

	private List<Member> readAllMembersFromDatabase() {
		EntityManager otherEntityManager = entityManagerFactory.createEntityManager();
		List<Member> members = otherEntityManager.createQuery("SELECT m FROM Member m", Member.class)
				.getResultList();
		otherEntityManager.close();
		return members;
	}
}