package com.shahzeb.gym.view.swing;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JButtonFixture;
import org.assertj.swing.fixture.JTextComponentFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.shahzeb.gym.controller.BookingController;
import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;

@RunWith(GUITestRunner.class)
public class GymSwingViewTest extends AssertJSwingJUnitTestCase {

	private FrameFixture window;
	

	private GymSwingView gymSwingView;
	
	@Mock
	private BookingController bookingController;

	private AutoCloseable closeable;

	@Override
	protected void onSetUp() {
		closeable = MockitoAnnotations.openMocks(this);
		GuiActionRunner.execute(() -> {
			gymSwingView = new GymSwingView();
			gymSwingView.setBookingController(bookingController);
			return gymSwingView;
		});
		window = new FrameFixture(robot(), gymSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() throws Exception {
		closeable.close();
	}

	@Test
	@GUITest
	public void testControlsInitialStates() {
		window.label(JLabelMatcher.withText("Class name"));
		window.textBox("classNameTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("Capacity"));
		window.textBox("capacityTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add Class")).requireDisabled();
		window.list("classList");
		window.button(JButtonMatcher.withText("Delete Class")).requireDisabled();
		window.label(JLabelMatcher.withText("Member name"));
		window.textBox("memberNameTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("Email"));
		window.textBox("memberEmailTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add Member")).requireDisabled();
		window.list("memberList");
		window.button(JButtonMatcher.withText("Delete Member")).requireDisabled();
		window.button(JButtonMatcher.withText("Book")).requireDisabled();
		window.button(JButtonMatcher.withText("Cancel Booking")).requireDisabled();
		window.label("errorMessageLabel").requireText(" ");
	}
	
	@Test
	@GUITest
	public void testWhenClassNameAndCapacityAreNonEmptyThenAddClassButtonShouldBeEnabled() {
		window.textBox("classNameTextBox").enterText("Yoga");
		window.textBox("capacityTextBox").enterText("10");
		window.button(JButtonMatcher.withText("Add Class")).requireEnabled();
	}
	
	@Test
	@GUITest
	public void testWhenEitherClassNameOrCapacityAreBlankThenAddClassButtonShouldBeDisabled() {
		JTextComponentFixture classNameTextBox = window.textBox("classNameTextBox");
		JTextComponentFixture capacityTextBox = window.textBox("capacityTextBox");
		classNameTextBox.enterText("Yoga");
		capacityTextBox.enterText(" ");
		window.button(JButtonMatcher.withText("Add Class")).requireDisabled();
		classNameTextBox.setText("");
		capacityTextBox.setText("");
		classNameTextBox.enterText(" ");
		capacityTextBox.enterText("10");
		window.button(JButtonMatcher.withText("Add Class")).requireDisabled();
	}

	@Test
	@GUITest
	public void testWhenMemberNameAndEmailAreNonEmptyThenAddMemberButtonShouldBeEnabled() {
		window.textBox("memberNameTextBox").enterText("Alice");
		window.textBox("memberEmailTextBox").enterText("alice@example.com");
		window.button(JButtonMatcher.withText("Add Member")).requireEnabled();
	}
	
	@Test
	@GUITest
	public void testWhenEitherMemberNameOrEmailAreBlankThenAddMemberButtonShouldBeDisabled() {
		JTextComponentFixture memberNameTextBox = window.textBox("memberNameTextBox");
		JTextComponentFixture memberEmailTextBox = window.textBox("memberEmailTextBox");
		memberNameTextBox.enterText("Alice");
		memberEmailTextBox.enterText(" ");
		window.button(JButtonMatcher.withText("Add Member")).requireDisabled();
		memberNameTextBox.setText("");
		memberEmailTextBox.setText("");
		memberNameTextBox.enterText(" ");
		memberEmailTextBox.enterText("alice@example.com");
		window.button(JButtonMatcher.withText("Add Member")).requireDisabled();
	}

	@Test
	@GUITest
	public void testDeleteClassButtonShouldBeEnabledOnlyWhenAClassIsSelected() {
		GuiActionRunner.execute(() -> gymSwingView.getClassListModel().addElement(new FitnessClass("Yoga", 10)));
		window.list("classList").selectItem(0);
		JButtonFixture deleteClassButton = window.button(JButtonMatcher.withText("Delete Class"));
		deleteClassButton.requireEnabled();
		window.list("classList").clearSelection();
		deleteClassButton.requireDisabled();
	}
	@Test
	@GUITest
	public void testDeleteMemberButtonShouldBeEnabledOnlyWhenAMemberIsSelected() {
		GuiActionRunner.execute(
				() -> gymSwingView.getMemberListModel().addElement(new Member("Alice", "alice@example.com")));
		window.list("memberList").selectItem(0);
		JButtonFixture deleteMemberButton = window.button(JButtonMatcher.withText("Delete Member"));
		deleteMemberButton.requireEnabled();
		window.list("memberList").clearSelection();
		deleteMemberButton.requireDisabled();
	}
	
	@Test
	@GUITest
	public void testBookAndCancelBookingButtonsShouldBeEnabledOnlyWhenAClassAndAMemberAreSelected() {
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(new FitnessClass("Yoga", 10));
			gymSwingView.getMemberListModel().addElement(new Member("Alice", "alice@example.com"));
		});
		JButtonFixture bookButton = window.button(JButtonMatcher.withText("Book"));
		JButtonFixture cancelBookingButton = window.button(JButtonMatcher.withText("Cancel Booking"));
		window.list("classList").selectItem(0);
		bookButton.requireDisabled();
		cancelBookingButton.requireDisabled();
		window.list("memberList").selectItem(0);
		bookButton.requireEnabled();
		cancelBookingButton.requireEnabled();
		window.list("classList").clearSelection();
		bookButton.requireDisabled();
		cancelBookingButton.requireDisabled();
	}
	
	@Test
	public void testShowAllFitnessClassesShouldAddClassDescriptionsToTheList() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		FitnessClass spinning = new FitnessClass("Spinning", 8);
		GuiActionRunner.execute(() -> gymSwingView.showAllFitnessClasses(asList(yoga, spinning)));
		String[] listContents = window.list("classList").contents();
		assertThat(listContents).containsExactly("Yoga (0/10)", "Spinning (0/8)");
	}
	
	@Test
	public void testShowAllMembersShouldAddMemberDescriptionsToTheList() {
		Member alice = new Member("Alice", "alice@example.com");
		Member bob = new Member("Bob", "bob@example.com");
		GuiActionRunner.execute(() -> gymSwingView.showAllMembers(asList(alice, bob)));
		String[] listContents = window.list("memberList").contents();
		assertThat(listContents).containsExactly("Alice (alice@example.com)", "Bob (bob@example.com)");
	}
	
	@Test
	public void testShowErrorForFitnessClassShouldShowTheMessageInTheErrorLabel() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		GuiActionRunner.execute(() -> gymSwingView.showError("Fitness class is full", yoga));
		window.label("errorMessageLabel").requireText("Fitness class is full: Yoga (0/10)");
	}

	@Test
	public void testShowErrorForMemberShouldShowTheMessageInTheErrorLabel() {
		Member alice = new Member("Alice", "alice@example.com");
		GuiActionRunner.execute(() -> gymSwingView.showError("No existing member", alice));
		window.label("errorMessageLabel").requireText("No existing member: Alice (alice@example.com)");
	}
	
	@Test
	public void testFitnessClassAddedShouldAddTheClassToTheListAndResetTheErrorLabel() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		GuiActionRunner.execute(() -> {
			gymSwingView.showError("some error", yoga);
			gymSwingView.fitnessClassAdded(yoga);
		});
		assertThat(window.list("classList").contents()).containsExactly("Yoga (0/10)");
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testFitnessClassRemovedShouldRemoveTheClassFromTheListAndResetTheErrorLabel() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		FitnessClass spinning = new FitnessClass("Spinning", 8);
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(yoga);
			gymSwingView.getClassListModel().addElement(spinning);
			gymSwingView.showError("some error", yoga);
			gymSwingView.fitnessClassRemoved(yoga);
		});
		assertThat(window.list("classList").contents()).containsExactly("Spinning (0/8)");
		window.label("errorMessageLabel").requireText(" ");
	}
	
	@Test
	public void testMemberAddedShouldAddTheMemberToTheListAndResetTheErrorLabel() {
		Member alice = new Member("Alice", "alice@example.com");
		GuiActionRunner.execute(() -> {
			gymSwingView.showError("some error", alice);
			gymSwingView.memberAdded(alice);
		});
		assertThat(window.list("memberList").contents()).containsExactly("Alice (alice@example.com)");
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testMemberRemovedShouldRemoveTheMemberFromTheListAndResetTheErrorLabel() {
		Member alice = new Member("Alice", "alice@example.com");
		Member bob = new Member("Bob", "bob@example.com");
		GuiActionRunner.execute(() -> {
			gymSwingView.getMemberListModel().addElement(alice);
			gymSwingView.getMemberListModel().addElement(bob);
			gymSwingView.showError("some error", alice);
			gymSwingView.memberRemoved(alice);
		});
		assertThat(window.list("memberList").contents()).containsExactly("Bob (bob@example.com)");
		window.label("errorMessageLabel").requireText(" ");
	}
	@Test
	public void testMemberBookedShouldUpdateTheClassInTheListAndResetTheErrorLabel() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		FitnessClass spinning = new FitnessClass("Spinning", 8);
		Member alice = new Member("Alice", "alice@example.com");
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(yoga);
			gymSwingView.getClassListModel().addElement(spinning);
			gymSwingView.showError("some error", yoga);
			gymSwingView.memberBooked(yoga, alice);
		});
		assertThat(window.list("classList").contents()).containsExactly("Yoga (1/10)", "Spinning (0/8)");
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	public void testBookingCancelledShouldUpdateTheClassInTheListAndResetTheErrorLabel() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		Member alice = new Member("Alice", "alice@example.com");
		yoga.getMembers().add(alice);
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(yoga);
			gymSwingView.showError("some error", yoga);
			gymSwingView.bookingCancelled(yoga, alice);
		});
		assertThat(window.list("classList").contents()).containsExactly("Yoga (0/10)");
		window.label("errorMessageLabel").requireText(" ");
	}
	
	@Test
	public void testBookingCancelledShouldRemoveTheMemberWithTheSameIdEvenIfItIsAnotherObject() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		Member aliceInTheClass = new Member("Alice", "alice@example.com");
		aliceInTheClass.setId(1L);
		Member aliceInTheMemberList = new Member("Alice", "alice@example.com");
		aliceInTheMemberList.setId(1L);
		yoga.getMembers().add(aliceInTheClass);
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(yoga);
			gymSwingView.bookingCancelled(yoga, aliceInTheMemberList);
		});
		assertThat(window.list("classList").contents()).containsExactly("Yoga (0/10)");
	}

	
	@Test
	@GUITest
	public void testAddClassButtonShouldDelegateToBookingControllerNewFitnessClass() {
		window.textBox("classNameTextBox").enterText("Yoga");
		window.textBox("capacityTextBox").enterText("10");
		window.button(JButtonMatcher.withText("Add Class")).click();
		verify(bookingController).newFitnessClass(
				argThat(fitnessClass -> fitnessClass.getName().equals("Yoga") && fitnessClass.getCapacity() == 10));
	}
	@Test
	@GUITest
	public void testAddClassButtonWhenCapacityIsNotANumberShouldShowAnErrorAndNotCallTheController() {
		window.textBox("classNameTextBox").enterText("Yoga");
		window.textBox("capacityTextBox").enterText("abc");
		window.button(JButtonMatcher.withText("Add Class")).click();
		window.label("errorMessageLabel").requireText("Capacity must be a number: abc");
		verifyNoInteractions(bookingController);
	}
	@Test
	@GUITest
	public void testAddMemberButtonShouldDelegateToBookingControllerNewMember() {
		window.textBox("memberNameTextBox").enterText("Alice");
		window.textBox("memberEmailTextBox").enterText("alice@example.com");
		window.button(JButtonMatcher.withText("Add Member")).click();
		verify(bookingController).newMember(argThat(
				member -> member.getName().equals("Alice") && member.getEmail().equals("alice@example.com")));
	}

	@Test
	@GUITest
	public void testDeleteClassButtonShouldDelegateToBookingControllerDeleteFitnessClass() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		FitnessClass spinning = new FitnessClass("Spinning", 8);
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(yoga);
			gymSwingView.getClassListModel().addElement(spinning);
		});
		window.list("classList").selectItem(1);
		window.button(JButtonMatcher.withText("Delete Class")).click();
		verify(bookingController).deleteFitnessClass(spinning);
	}
	
	@Test
	@GUITest
	public void testDeleteMemberButtonShouldDelegateToBookingControllerDeleteMember() {
		Member alice = new Member("Alice", "alice@example.com");
		Member bob = new Member("Bob", "bob@example.com");
		GuiActionRunner.execute(() -> {
			gymSwingView.getMemberListModel().addElement(alice);
			gymSwingView.getMemberListModel().addElement(bob);
		});
		window.list("memberList").selectItem(1);
		window.button(JButtonMatcher.withText("Delete Member")).click();
		verify(bookingController).deleteMember(bob);
	}

	@Test
	@GUITest
	public void testBookButtonShouldDelegateToBookingControllerBookMember() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		Member alice = new Member("Alice", "alice@example.com");
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(yoga);
			gymSwingView.getMemberListModel().addElement(alice);
		});
		window.list("classList").selectItem(0);
		window.list("memberList").selectItem(0);
		window.button(JButtonMatcher.withText("Book")).click();
		verify(bookingController).bookMember(yoga, alice);
	}

	@Test
	@GUITest
	public void testCancelBookingButtonShouldDelegateToBookingControllerCancelBooking() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		Member alice = new Member("Alice", "alice@example.com");
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(yoga);
			gymSwingView.getMemberListModel().addElement(alice);
		});
		window.list("classList").selectItem(0);
		window.list("memberList").selectItem(0);
		window.button(JButtonMatcher.withText("Cancel Booking")).click();
		verify(bookingController).cancelBooking(yoga, alice);
	}
	@Test
	public void testMemberRemovedShouldAlsoRemoveTheMemberFromTheClassesInTheList() {
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		FitnessClass pilates = new FitnessClass("Pilates", 8);
		Member aliceInTheClass = new Member("Alice", "alice@example.com");
		aliceInTheClass.setId(1L);
		Member bob = new Member("Bob", "bob@example.com");
		bob.setId(2L);
		yoga.getMembers().add(aliceInTheClass);
		pilates.getMembers().add(bob);
		Member aliceInTheMemberList = new Member("Alice", "alice@example.com");
		aliceInTheMemberList.setId(1L);
		GuiActionRunner.execute(() -> {
			gymSwingView.getClassListModel().addElement(yoga);
			gymSwingView.getClassListModel().addElement(pilates);
			gymSwingView.getMemberListModel().addElement(aliceInTheMemberList);
			gymSwingView.memberRemoved(aliceInTheMemberList);
		});
		assertThat(window.list("classList").contents()).containsExactly("Yoga (0/10)", "Pilates (1/8)");
	}
}