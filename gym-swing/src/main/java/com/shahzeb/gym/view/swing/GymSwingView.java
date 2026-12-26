package com.shahzeb.gym.view.swing;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionListener;

import com.shahzeb.gym.controller.BookingController;
import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;
import com.shahzeb.gym.view.GymView;

public class GymSwingView extends JFrame implements GymView {

	private static final long serialVersionUID = 1L;

	private JTextField classNameTextBox;
	private JTextField capacityTextBox;
	private JTextField memberNameTextBox;
	private JTextField memberEmailTextBox;
	private JButton btnAddClass;
	private JButton btnAddMember;
	private DefaultListModel<FitnessClass> classListModel;
	private DefaultListModel<Member> memberListModel;
	private JList<FitnessClass> classList;
	private JList<Member> memberList;
	private JButton btnDeleteClass;
	private JButton btnDeleteMember;
	private JButton btnBook;
	private JButton btnCancelBooking;
	private transient BookingController bookingController;
	private JLabel errorMessageLabel;

	public GymSwingView() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setTitle("Gym Class Booking");
		JPanel contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWeights = new double[] { 0.0, 1.0, 0.0, 1.0 };
		gridBagLayout.rowWeights = new double[] { 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0 };
		contentPane.setLayout(gridBagLayout);

		contentPane.add(new JLabel("Class name"), cell(0, 0, 1));
		classNameTextBox = new JTextField();
		classNameTextBox.setName("classNameTextBox");
		contentPane.add(classNameTextBox, cell(1, 0, 1));

		contentPane.add(new JLabel("Member name"), cell(2, 0, 1));
		memberNameTextBox = new JTextField();
		memberNameTextBox.setName("memberNameTextBox");
		contentPane.add(memberNameTextBox, cell(3, 0, 1));

		contentPane.add(new JLabel("Capacity"), cell(0, 1, 1));
		capacityTextBox = new JTextField();
		capacityTextBox.setName("capacityTextBox");
		contentPane.add(capacityTextBox, cell(1, 1, 1));

		contentPane.add(new JLabel("Email"), cell(2, 1, 1));
		memberEmailTextBox = new JTextField();
		memberEmailTextBox.setName("memberEmailTextBox");
		contentPane.add(memberEmailTextBox, cell(3, 1, 1));

		btnAddClass = new JButton("Add Class");
		btnAddClass.setEnabled(false);
		contentPane.add(btnAddClass, cell(0, 2, 2));
		
		
		
		KeyAdapter btnAddClassEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				btnAddClass.setEnabled(
						!classNameTextBox.getText().trim().isEmpty() && !capacityTextBox.getText().trim().isEmpty());
			}
		};
		classNameTextBox.addKeyListener(btnAddClassEnabler);
		capacityTextBox.addKeyListener(btnAddClassEnabler);
		btnAddClass.addActionListener(e -> {
			try {
				int capacity = Integer.parseInt(capacityTextBox.getText());
				bookingController.newFitnessClass(new FitnessClass(classNameTextBox.getText(), capacity));
			} catch (NumberFormatException ex) {
				errorMessageLabel.setText("Capacity must be a number: " + capacityTextBox.getText());
			}
		});

		btnAddMember = new JButton("Add Member");
		btnAddMember.setEnabled(false);
		contentPane.add(btnAddMember, cell(2, 2, 2));
		
		KeyAdapter btnAddMemberEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				btnAddMember.setEnabled(
						!memberNameTextBox.getText().trim().isEmpty() && !memberEmailTextBox.getText().trim().isEmpty());
			}
		};
		memberNameTextBox.addKeyListener(btnAddMemberEnabler);
		memberEmailTextBox.addKeyListener(btnAddMemberEnabler);
		btnAddMember.addActionListener(
				e -> bookingController.newMember(new Member(memberNameTextBox.getText(), memberEmailTextBox.getText())));

		classListModel = new DefaultListModel<>();
		classList = new JList<>(classListModel);
		classList.setName("classList");
		classList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		classList.setCellRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
					boolean cellHasFocus) {
				return super.getListCellRendererComponent(list, getDisplayString((FitnessClass) value), index,
						isSelected, cellHasFocus);
			}
		});
		
		contentPane.add(new JScrollPane(classList), cell(0, 3, 2));

		memberListModel = new DefaultListModel<>();
		memberList = new JList<>(memberListModel);
		memberList.setName("memberList");
		memberList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		memberList.setCellRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
					boolean cellHasFocus) {
				return super.getListCellRendererComponent(list, getDisplayString((Member) value), index, isSelected,
						cellHasFocus);
			}
		});
		contentPane.add(new JScrollPane(memberList), cell(2, 3, 2));

		btnDeleteClass = new JButton("Delete Class");
		btnDeleteClass.setEnabled(false);
		contentPane.add(btnDeleteClass, cell(0, 4, 2));
		
		classList.addListSelectionListener(e -> btnDeleteClass.setEnabled(classList.getSelectedIndex() != -1));
		btnDeleteClass.addActionListener(e -> bookingController.deleteFitnessClass(classList.getSelectedValue()));
		btnDeleteMember = new JButton("Delete Member");
		btnDeleteMember.setEnabled(false);
		contentPane.add(btnDeleteMember, cell(2, 4, 2));
		
		memberList.addListSelectionListener(e -> btnDeleteMember.setEnabled(memberList.getSelectedIndex() != -1));
		btnDeleteMember.addActionListener(e -> bookingController.deleteMember(memberList.getSelectedValue()));
		btnBook = new JButton("Book");
		btnBook.setEnabled(false);
		contentPane.add(btnBook, cell(0, 5, 2));

		btnCancelBooking = new JButton("Cancel Booking");
		btnCancelBooking.setEnabled(false);
		contentPane.add(btnCancelBooking, cell(2, 5, 2));
		
		ListSelectionListener bookingButtonsEnabler = e -> {
			boolean classAndMemberSelected = classList.getSelectedIndex() != -1 && memberList.getSelectedIndex() != -1;
			btnBook.setEnabled(classAndMemberSelected);
			btnCancelBooking.setEnabled(classAndMemberSelected);
		};
		classList.addListSelectionListener(bookingButtonsEnabler);
		memberList.addListSelectionListener(bookingButtonsEnabler);
		btnBook.addActionListener(
				e -> bookingController.bookMember(classList.getSelectedValue(), memberList.getSelectedValue()));
		btnCancelBooking.addActionListener(
				e -> bookingController.cancelBooking(classList.getSelectedValue(), memberList.getSelectedValue()));
		errorMessageLabel = new JLabel(" ");
		errorMessageLabel.setName("errorMessageLabel");
		contentPane.add(errorMessageLabel, cell(0, 6, 4));

		pack();
	}
	

	public void setBookingController(BookingController bookingController) {
		this.bookingController = bookingController;
	}

	private void refreshFitnessClass(FitnessClass fitnessClass) {
		classListModel.set(classListModel.indexOf(fitnessClass), fitnessClass);
	}
	
	private void resetErrorLabel() {
		errorMessageLabel.setText(" ");
	}

	String getDisplayString(Member member) {
		return member.getName() + " (" + member.getEmail() + ")";
	}
	
	String getDisplayString(FitnessClass fitnessClass) {
		return fitnessClass.getName() + " (" + fitnessClass.getMembers().size() + "/" + fitnessClass.getCapacity()
				+ ")";
	}
	
	DefaultListModel<FitnessClass> getClassListModel() {
		return classListModel;
	}
	

	DefaultListModel<Member> getMemberListModel() {
		return memberListModel;
	}

	private static GridBagConstraints cell(int gridx, int gridy, int gridwidth) {
		GridBagConstraints constraints = new GridBagConstraints();
		constraints.gridx = gridx;
		constraints.gridy = gridy;
		constraints.gridwidth = gridwidth;
		constraints.fill = GridBagConstraints.BOTH;
		constraints.insets = new Insets(0, 0, 5, 5);
		return constraints;
	}

	@Override
	public void showAllFitnessClasses(List<FitnessClass> fitnessClasses) {
		fitnessClasses.stream().forEach(classListModel::addElement);
	}
	@Override
	public void fitnessClassAdded(FitnessClass fitnessClass) {
		classListModel.addElement(fitnessClass);
		resetErrorLabel();
	}

	@Override
	public void showError(String message, FitnessClass fitnessClass) {
		errorMessageLabel.setText(message + ": " + getDisplayString(fitnessClass));
	}

	@Override
	public void fitnessClassRemoved(FitnessClass fitnessClass) {
		classListModel.removeElement(fitnessClass);
		resetErrorLabel();
	}

	@Override
	public void showAllMembers(List<Member> members) {
		members.stream().forEach(memberListModel::addElement);
	}

	@Override
	public void memberAdded(Member member) {
		memberListModel.addElement(member);
		resetErrorLabel();
	}

	@Override
	public void memberRemoved(Member member) {
		memberListModel.removeElement(member);
		for (FitnessClass fitnessClass : Collections.list(classListModel.elements())) {
			fitnessClass.getMembers().removeIf(booked -> Objects.equals(booked.getId(), member.getId()));
			refreshFitnessClass(fitnessClass);
		}
		resetErrorLabel();
	}

	@Override
	public void showError(String message, Member member) {
		errorMessageLabel.setText(message + ": " + getDisplayString(member));
	}

	@Override
	public void memberBooked(FitnessClass fitnessClass, Member member) {
		fitnessClass.getMembers().add(member);
		refreshFitnessClass(fitnessClass);
		resetErrorLabel();
	}

	@Override
	public void bookingCancelled(FitnessClass fitnessClass, Member member) {
		fitnessClass.getMembers().removeIf(booked -> Objects.equals(booked.getId(), member.getId()));
		refreshFitnessClass(fitnessClass);
		resetErrorLabel();
	}
}