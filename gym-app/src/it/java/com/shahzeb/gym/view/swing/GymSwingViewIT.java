package com.shahzeb.gym.view.swing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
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

import com.shahzeb.gym.controller.BookingController;
import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;
import com.shahzeb.gym.transaction.TransactionManager;
import com.shahzeb.gym.transaction.jpa.JpaTransactionManager;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

@RunWith(GUITestRunner.class)
public class GymSwingViewIT extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"));

	private static EntityManagerFactory entityManagerFactory;

	private TransactionManager transactionManager;
	private BookingController bookingController;
	private GymSwingView gymSwingView;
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
		GuiActionRunner.execute(() -> {
			gymSwingView = new GymSwingView();
			bookingController = new BookingController(gymSwingView, transactionManager);
			gymSwingView.setBookingController(bookingController);
			return gymSwingView;
		});
		window = new FrameFixture(robot(), gymSwingView);
		window.show();
	}

	@Test
	@GUITest
	public void testAllFitnessClasses() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		FitnessClass pilates = new FitnessClass("Pilates", 8);
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.save(yoga);
			fitnessClassRepository.save(pilates);
			return null;
		});
		GuiActionRunner.execute(() -> bookingController.allFitnessClasses());
		assertThat(window.list("classList").contents()).containsExactly("Yoga (0/10)", "Pilates (0/8)");
	}

	@Test
	@GUITest
	public void testAddClassButtonSuccess() {
		window.textBox("classNameTextBox").enterText("Yoga");
		window.textBox("capacityTextBox").enterText("10");
		window.button(JButtonMatcher.withText("Add Class")).click();
		assertThat(window.list("classList").contents()).containsExactly("Yoga (0/10)");
	}

	@Test
	@GUITest
	public void testAddClassButtonError() {
		window.textBox("classNameTextBox").enterText("Yoga");
		window.textBox("capacityTextBox").enterText("0");
		window.button(JButtonMatcher.withText("Add Class")).click();
		assertThat(window.list("classList").contents()).isEmpty();
		window.label("errorMessageLabel").requireText("Capacity must be positive: Yoga (0/0)");
	}

	@Test
	@GUITest
	public void testDeleteClassButtonSuccess() {
		GuiActionRunner.execute(() -> bookingController.newFitnessClass(new FitnessClass("Yoga", 10)));
		window.list("classList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Class")).click();
		assertThat(window.list("classList").contents()).isEmpty();
	}

	@Test
	@GUITest
	public void testDeleteClassButtonError() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		GuiActionRunner.execute(() -> bookingController.newFitnessClass(yoga));
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.delete(fitnessClassRepository.findById(yoga.getId()));
			return null;
		});
		window.list("classList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Class")).click();
		assertThat(window.list("classList").contents()).containsExactly("Yoga (0/10)");
		window.label("errorMessageLabel").requireText("No existing fitness class: Yoga (0/10)");
	}

	@Test
	@GUITest
	public void testAllMembers() {
		Member alice = new Member("Alice", "alice@example.com");
		Member bob = new Member("Bob", "bob@example.com");
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			memberRepository.save(alice);
			memberRepository.save(bob);
			return null;
		});
		GuiActionRunner.execute(() -> bookingController.allMembers());
		assertThat(window.list("memberList").contents()).containsExactly("Alice (alice@example.com)", "Bob (bob@example.com)");
	}

	@Test
	@GUITest
	public void testAddMemberButtonSuccess() {
		window.textBox("memberNameTextBox").enterText("Alice");
		window.textBox("memberEmailTextBox").enterText("alice@example.com");
		window.button(JButtonMatcher.withText("Add Member")).click();
		assertThat(window.list("memberList").contents()).containsExactly("Alice (alice@example.com)");
	}

	@Test
	@GUITest
	public void testDeleteMemberButtonSuccess() {
		GuiActionRunner.execute(() -> bookingController.newMember(new Member("Alice", "alice@example.com")));
		window.list("memberList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Member")).click();
		assertThat(window.list("memberList").contents()).isEmpty();
	}

	@Test
	@GUITest
	public void testDeleteMemberButtonError() {
		Member alice = new Member("Alice", "alice@example.com");
		GuiActionRunner.execute(() -> bookingController.newMember(alice));
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			memberRepository.delete(memberRepository.findById(alice.getId()));
			return null;
		});
		window.list("memberList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Member")).click();
		assertThat(window.list("memberList").contents()).containsExactly("Alice (alice@example.com)");
		window.label("errorMessageLabel").requireText("No existing member: Alice (alice@example.com)");
	}

	@Test
	@GUITest
	public void testBookButtonSuccess() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		Member alice = new Member("Alice", "alice@example.com");
		GuiActionRunner.execute(() -> {
			bookingController.newFitnessClass(yoga);
			bookingController.newMember(alice);
		});
		window.list("classList").selectItem(0);
		window.list("memberList").selectItem(0);
		window.button(JButtonMatcher.withText("Book")).click();
		assertThat(window.list("classList").contents()).containsExactly("Yoga (1/10)");
		assertThat(membersBookedInDatabase(yoga)).extracting(Member::getName).containsExactly("Alice");
	}

	@Test
	@GUITest
	public void testBookButtonErrorWhenClassIsFull() {
		FitnessClass yoga = new FitnessClass("Yoga", 1);
		Member alice = new Member("Alice", "alice@example.com");
		Member bob = new Member("Bob", "bob@example.com");
		GuiActionRunner.execute(() -> {
			bookingController.newFitnessClass(yoga);
			bookingController.newMember(alice);
			bookingController.newMember(bob);
			bookingController.bookMember(yoga, bob);
		});
		window.list("classList").selectItem(0);
		window.list("memberList").selectItem(0);
		window.button(JButtonMatcher.withText("Book")).click();
		window.label("errorMessageLabel").requireText("Fitness class is full: Yoga (1/1)");
		assertThat(membersBookedInDatabase(yoga)).extracting(Member::getName).containsExactly("Bob");
	}

	@Test
	@GUITest
	public void testCancelBookingButtonSuccess() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		Member alice = new Member("Alice", "alice@example.com");
		GuiActionRunner.execute(() -> {
			bookingController.newFitnessClass(yoga);
			bookingController.newMember(alice);
			bookingController.bookMember(yoga, alice);
		});
		window.list("classList").selectItem(0);
		window.list("memberList").selectItem(0);
		window.button(JButtonMatcher.withText("Cancel Booking")).click();
		assertThat(window.list("classList").contents()).containsExactly("Yoga (0/10)");
		assertThat(membersBookedInDatabase(yoga)).isEmpty();
	}

	private List<Member> membersBookedInDatabase(FitnessClass fitnessClass) {
		return transactionManager.doInTransaction((memberRepository, fitnessClassRepository) ->
				fitnessClassRepository.findById(fitnessClass.getId()).getMembers());
	}
}