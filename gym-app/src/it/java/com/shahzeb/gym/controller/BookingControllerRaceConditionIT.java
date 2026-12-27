package com.shahzeb.gym.controller;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;
import com.shahzeb.gym.transaction.TransactionManager;
import com.shahzeb.gym.transaction.jpa.JpaTransactionManager;
import com.shahzeb.gym.view.GymView;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class BookingControllerRaceConditionIT {

	@ClassRule
	public static final MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"));

	private static EntityManagerFactory entityManagerFactory;

	@Mock
	private GymView gymView;

	private AutoCloseable closeable;
	private TransactionManager transactionManager;
	private BookingController bookingController;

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
		closeable = MockitoAnnotations.openMocks(this);
		transactionManager = new JpaTransactionManager(entityManagerFactory);
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.findAll().forEach(fitnessClassRepository::delete);
			memberRepository.findAll().forEach(memberRepository::delete);
			return null;
		});
		bookingController = new BookingController(gymView, transactionManager);
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testConcurrentBookingsOfTheLastPlace() {
		FitnessClass yoga = new FitnessClass("Yoga", 1);
		List<Member> members = IntStream.range(0, 10)
				.mapToObj(i -> new Member("Member " + i, "member" + i + "@example.com"))
				.collect(Collectors.toList());
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.save(yoga);
			members.forEach(memberRepository::save);
			return null;
		});
		List<Thread> threads = members.stream()
				.map(member -> new Thread(() -> bookingController.bookMember(yoga, member)))
				.peek(Thread::start)
				.collect(Collectors.toList());
		await().atMost(10, SECONDS).until(() -> threads.stream().noneMatch(Thread::isAlive));
		assertThat(membersBookedInDatabase(yoga)).hasSize(1);
	}

	@Test
	public void testConcurrentBookingsOfTheSameMember() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		Member alice = new Member("Alice", "alice@example.com");
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.save(yoga);
			memberRepository.save(alice);
			return null;
		});
		List<Thread> threads = IntStream.range(0, 10)
				.mapToObj(i -> new Thread(() -> bookingController.bookMember(yoga, alice)))
				.peek(Thread::start)
				.collect(Collectors.toList());
		await().atMost(10, SECONDS).until(() -> threads.stream().noneMatch(Thread::isAlive));
		assertThat(membersBookedInDatabase(yoga)).hasSize(1);
	}
	
	@Test
	public void testConcurrentBookingsOfTheLastPlaceFromDifferentApplications() {
		FitnessClass yoga = new FitnessClass("Yoga", 1);
		List<Member> members = IntStream.range(0, 10)
				.mapToObj(i -> new Member("Member " + i, "member" + i + "@example.com"))
				.collect(Collectors.toList());
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.save(yoga);
			members.forEach(memberRepository::save);
			return null;
		});
		List<Thread> threads = members.stream()
				.map(member -> new Thread(
						() -> new BookingController(gymView, transactionManager).bookMember(yoga, member)))
				.peek(Thread::start)
				.collect(Collectors.toList());
		await().atMost(10, SECONDS).until(() -> threads.stream().noneMatch(Thread::isAlive));
		assertThat(membersBookedInDatabase(yoga)).hasSize(1);
		verify(gymView, times(1)).memberBooked(any(), any());
		verify(gymView, times(9)).showError(eq("Fitness class is full"), any(FitnessClass.class));	}

	private List<Member> membersBookedInDatabase(FitnessClass fitnessClass) {
		return transactionManager.doInTransaction((memberRepository, fitnessClassRepository) ->
				fitnessClassRepository.findById(fitnessClass.getId()).getMembers());
	}
	@Test
	public void testBookingWaitsForAnotherApplicationThatIsBookingTheSameClass() {
		FitnessClass yoga = new FitnessClass("Yoga", 1);
		Member alice = new Member("Alice", "alice@example.com");
		Member bob = new Member("Bob", "bob@example.com");
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.save(yoga);
			memberRepository.save(alice);
			memberRepository.save(bob);
			return null;
		});
		Thread otherApplication = new Thread(
				() -> new BookingController(gymView, transactionManager).bookMember(yoga, bob));
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			FitnessClass existingClass = fitnessClassRepository.findById(yoga.getId());
			otherApplication.start();
			waitAtMostFiveSecondsFor(otherApplication);
			existingClass.getMembers().add(memberRepository.findById(alice.getId()));
			return null;
		});
		await().atMost(10, SECONDS).until(() -> !otherApplication.isAlive());
		assertThat(membersBookedInDatabase(yoga)).extracting(Member::getName).containsExactly("Alice");
		verify(gymView).showError(eq("Fitness class is full"), any(FitnessClass.class));
	}

	private void waitAtMostFiveSecondsFor(Thread thread) {
		try {
			thread.join(5000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}