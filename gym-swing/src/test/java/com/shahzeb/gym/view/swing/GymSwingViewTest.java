package com.shahzeb.gym.view.swing;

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

import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;

@RunWith(GUITestRunner.class)
public class GymSwingViewTest extends AssertJSwingJUnitTestCase {

	private FrameFixture window;

	private GymSwingView gymSwingView;

	@Override
	protected void onSetUp() {
		GuiActionRunner.execute(() -> {
			gymSwingView = new GymSwingView();
			return gymSwingView;
		});
		window = new FrameFixture(robot(), gymSwingView);
		window.show();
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
}