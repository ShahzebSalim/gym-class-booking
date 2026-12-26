package com.shahzeb.gym.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.launcher.ApplicationLauncher.application;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;
import com.shahzeb.gym.transaction.TransactionManager;
import com.shahzeb.gym.transaction.jpa.JpaTransactionManager;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

@RunWith(GUITestRunner.class)
public class GymSwingAppE2E extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"));

	private static EntityManagerFactory entityManagerFactory;

	private TransactionManager transactionManager;
	private FrameFixture window;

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

	@Override
	protected void onSetUp() {
		transactionManager = new JpaTransactionManager(entityManagerFactory);
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.findAll().forEach(fitnessClassRepository::delete);
			memberRepository.findAll().forEach(memberRepository::delete);
			return null;
		});
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			Member alice = new Member("Alice", "alice@example.com");
			memberRepository.save(alice);
			memberRepository.save(new Member("Bob", "bob@example.com"));
			FitnessClass yoga = new FitnessClass("Yoga", 10);
			yoga.getMembers().add(alice);
			fitnessClassRepository.save(yoga);
			fitnessClassRepository.save(new FitnessClass("Pilates", 8));
			return null;
		});
		application(GymSwingApp.class).withArgs(
				"--mysql-host=" + mysql.getHost(),
				"--mysql-port=" + mysql.getMappedPort(3306),
				"--db-name=" + mysql.getDatabaseName(),
				"--db-user=" + mysql.getUsername(),
				"--db-password=" + mysql.getPassword()).start();
		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
			@Override
			protected boolean isMatching(JFrame frame) {
				return "Gym Class Booking".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());
	}

	@Test
	@GUITest
	public void testOnStartAllDatabaseElementsAreShown() {
		assertThat(window.list("classList").contents()).containsExactly("Yoga (1/10)", "Pilates (0/8)");
		assertThat(window.list("memberList").contents()).containsExactly("Alice (alice@example.com)", "Bob (bob@example.com)");
	}
	@Test
	@GUITest
	public void testAddClassButtonSuccess() {
		window.textBox("classNameTextBox").enterText("Spinning");
		window.textBox("capacityTextBox").enterText("12");
		window.button(JButtonMatcher.withText("Add Class")).click();
		assertThat(window.list("classList").contents()).contains("Spinning (0/12)");
	}

	@Test
	@GUITest
	public void testAddClassButtonError() {
		window.textBox("classNameTextBox").enterText("Spinning");
		window.textBox("capacityTextBox").enterText("0");
		window.button(JButtonMatcher.withText("Add Class")).click();
		window.label("errorMessageLabel").requireText("Capacity must be positive: Spinning (0/0)");
	}

	@Test
	@GUITest
	public void testAddMemberButtonSuccess() {
		window.textBox("memberNameTextBox").enterText("Carol");
		window.textBox("memberEmailTextBox").enterText("carol@example.com");
		window.button(JButtonMatcher.withText("Add Member")).click();
		assertThat(window.list("memberList").contents()).contains("Carol (carol@example.com)");
	}

	@Test
	@GUITest
	public void testDeleteMemberButtonSuccess() {
		window.list("memberList").selectItem(Pattern.compile(".*Bob.*"));
		window.button(JButtonMatcher.withText("Delete Member")).click();
		assertThat(window.list("memberList").contents()).noneMatch(e -> e.contains("Bob"));
	}

	@Test
	@GUITest
	public void testBookButtonSuccess() {
		window.list("classList").selectItem(Pattern.compile(".*Pilates.*"));
		window.list("memberList").selectItem(Pattern.compile(".*Bob.*"));
		window.button(JButtonMatcher.withText("Book")).click();
		assertThat(window.list("classList").contents()).contains("Pilates (1/8)");
	}

	@Test
	@GUITest
	public void testBookButtonError() {
		window.list("classList").selectItem(Pattern.compile(".*Yoga.*"));
		window.list("memberList").selectItem(Pattern.compile(".*Alice.*"));
		window.button(JButtonMatcher.withText("Book")).click();
		window.label("errorMessageLabel").requireText("Member already booked: Yoga (1/10)");
	}

	@Test
	@GUITest
	public void testCancelBookingButtonSuccess() {
		window.list("classList").selectItem(Pattern.compile(".*Yoga.*"));
		window.list("memberList").selectItem(Pattern.compile(".*Alice.*"));
		window.button(JButtonMatcher.withText("Cancel Booking")).click();
		assertThat(window.list("classList").contents()).contains("Yoga (0/10)");
	}

	@Test
	@GUITest
	public void testDeleteClassButtonSuccess() {
		window.list("classList").selectItem(Pattern.compile(".*Pilates.*"));
		window.button(JButtonMatcher.withText("Delete Class")).click();
		assertThat(window.list("classList").contents()).noneMatch(e -> e.contains("Pilates"));
	}

	@Test
	@GUITest
	public void testDeleteClassButtonError() {
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.findAll().stream()
					.filter(fitnessClass -> fitnessClass.getName().equals("Pilates"))
					.forEach(fitnessClassRepository::delete);
			return null;
		});
		window.list("classList").selectItem(Pattern.compile(".*Pilates.*"));
		window.button(JButtonMatcher.withText("Delete Class")).click();
		window.label("errorMessageLabel").requireText("No existing fitness class: Pilates (0/8)");
	}
	@Test
	@GUITest
	public void testDeleteMemberWithBookingsFreesTheirPlaces() {
		window.list("memberList").selectItem(Pattern.compile(".*Alice.*"));
		window.button(JButtonMatcher.withText("Delete Member")).click();
		assertThat(window.list("classList").contents()).contains("Yoga (0/10)");
	}
}