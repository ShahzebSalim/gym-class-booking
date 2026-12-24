package com.shahzeb.gym.controller;

import static java.util.Arrays.asList;
import static org.mockito.AdditionalAnswers.answer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.ignoreStubs;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;
import com.shahzeb.gym.repository.FitnessClassRepository;
import com.shahzeb.gym.repository.MemberRepository;
import com.shahzeb.gym.transaction.TransactionCode;
import com.shahzeb.gym.transaction.TransactionManager;
import com.shahzeb.gym.view.GymView;

public class BookingControllerTest {

	private TransactionManager transactionManager;
	private MemberRepository memberRepository;
	private FitnessClassRepository fitnessClassRepository;
	private GymView gymView;
	private BookingController bookingController;

	@Before
	public void setup() {
		memberRepository = mock(MemberRepository.class);
		fitnessClassRepository = mock(FitnessClassRepository.class);
		gymView = mock(GymView.class);
		transactionManager = mock(TransactionManager.class);
		when(transactionManager.doInTransaction(any()))
				.thenAnswer(answer((TransactionCode<?> code) -> code.apply(memberRepository, fitnessClassRepository)));
		bookingController = new BookingController(gymView, transactionManager);
	}

	@Test
	public void testAllFitnessClasses() {
		List<FitnessClass> fitnessClasses = asList(new FitnessClass("Spinning", 10));
		when(fitnessClassRepository.findAll()).thenReturn(fitnessClasses);
		bookingController.allFitnessClasses();
		verify(gymView).showAllFitnessClasses(fitnessClasses);
	}

	@Test
	public void testNewFitnessClassWhenCapacityIsPositive() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 1);
		bookingController.newFitnessClass(fitnessClass);
		InOrder inOrder = inOrder(fitnessClassRepository, gymView);
		inOrder.verify(fitnessClassRepository).save(fitnessClass);
		inOrder.verify(gymView).fitnessClassAdded(fitnessClass);
	}

	@Test
	public void testNewFitnessClassWhenCapacityIsNotPositive() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 0);
		bookingController.newFitnessClass(fitnessClass);
		verify(gymView).showError("Capacity must be positive", fitnessClass);
		verifyNoMoreInteractions(gymView);
		verifyNoInteractions(fitnessClassRepository);
	}

	@Test
	public void testDeleteFitnessClassWhenItExists() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 10);
		fitnessClass.setId(1L);
		when(fitnessClassRepository.findById(1L)).thenReturn(fitnessClass);
		bookingController.deleteFitnessClass(fitnessClass);
		InOrder inOrder = inOrder(fitnessClassRepository, gymView);
		inOrder.verify(fitnessClassRepository).delete(fitnessClass);
		inOrder.verify(gymView).fitnessClassRemoved(fitnessClass);
	}

	@Test
	public void testDeleteFitnessClassWhenItDoesNotExist() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 10);
		fitnessClass.setId(1L);
		when(fitnessClassRepository.findById(1L)).thenReturn(null);
		bookingController.deleteFitnessClass(fitnessClass);
		verify(gymView).showError("No existing fitness class", fitnessClass);
		verify(fitnessClassRepository, never()).delete(any());
		verifyNoMoreInteractions(ignoreStubs(fitnessClassRepository));
		verifyNoMoreInteractions(gymView);
	}
	
	@Test
	public void testAllMembers() {
		List<Member> members = asList(new Member("Alice", "alice@example.com"));
		when(memberRepository.findAll()).thenReturn(members);
		bookingController.allMembers();
		verify(gymView).showAllMembers(members);
	}
	@Test
	public void testNewMember() {
		Member member = new Member("Alice", "alice@example.com");
		bookingController.newMember(member);
		InOrder inOrder = inOrder(memberRepository, gymView);
		inOrder.verify(memberRepository).save(member);
		inOrder.verify(gymView).memberAdded(member);
	}
	
	@Test
	public void testDeleteMemberWhenItExistsAlsoRemovesItsBookings() {
		Member member = new Member("Alice", "alice@example.com");
		member.setId(1L);
		Member storedMember = new Member("Alice", "alice@example.com");
		storedMember.setId(1L);
		FitnessClass yoga = new FitnessClass("Yoga", 10);
		yoga.getMembers().add(storedMember);
		when(memberRepository.findById(1L)).thenReturn(storedMember);
		when(fitnessClassRepository.findAll()).thenReturn(asList(yoga));
		bookingController.deleteMember(member);
		assertThat(yoga.getMembers()).isEmpty();
		InOrder inOrder = inOrder(memberRepository, gymView);
		inOrder.verify(memberRepository).delete(storedMember);
		inOrder.verify(gymView).memberRemoved(member);
	}
	
	@Test
	public void testDeleteMemberWhenItDoesNotExist() {
		Member member = new Member("Alice", "alice@example.com");
		member.setId(1L);
		when(memberRepository.findById(1L)).thenReturn(null);
		bookingController.deleteMember(member);
		verify(gymView).showError("No existing member", member);
		verify(memberRepository, never()).delete(any());
		verifyNoMoreInteractions(ignoreStubs(memberRepository));
		verifyNoMoreInteractions(gymView);
	}
	
	@Test
	public void testBookMemberWhenClassHasFreePlaces() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 2);
		fitnessClass.setId(1L);
		Member member = new Member("Alice", "alice@example.com");
		member.setId(2L);
		FitnessClass storedClass = new FitnessClass("Yoga", 2);
		storedClass.setId(1L);
		Member storedMember = new Member("Alice", "alice@example.com");
		storedMember.setId(2L);
		when(fitnessClassRepository.findById(1L)).thenReturn(storedClass);
		when(memberRepository.findById(2L)).thenReturn(storedMember);
		bookingController.bookMember(fitnessClass, member);
		assertThat(storedClass.getMembers()).containsExactly(storedMember);
		verify(gymView).memberBooked(fitnessClass, member);
	}
	@Test
	public void testBookMemberWhenClassIsFull() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 2);
		fitnessClass.setId(1L);
		Member member = new Member("Alice", "alice@example.com");
		member.setId(3L);
		FitnessClass storedClass = new FitnessClass("Yoga", 2);
		storedClass.setId(1L);
		Member bob = new Member("Bob", "bob@example.com");
		Member carol = new Member("Carol", "carol@example.com");
		storedClass.getMembers().add(bob);
		storedClass.getMembers().add(carol);
		Member storedMember = new Member("Alice", "alice@example.com");
		storedMember.setId(3L);
		when(fitnessClassRepository.findById(1L)).thenReturn(storedClass);
		when(memberRepository.findById(3L)).thenReturn(storedMember);
		bookingController.bookMember(fitnessClass, member);
		assertThat(storedClass.getMembers()).containsExactly(bob, carol);
		verify(gymView).showError("Fitness class is full", fitnessClass);
		verify(gymView, never()).memberBooked(any(), any());
	}
	
	@Test
	public void testBookMemberWhenAlreadyBooked() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 2);
		fitnessClass.setId(1L);
		Member member = new Member("Alice", "alice@example.com");
		member.setId(2L);
		FitnessClass storedClass = new FitnessClass("Yoga", 2);
		storedClass.setId(1L);
		Member storedMember = new Member("Alice", "alice@example.com");
		storedMember.setId(2L);
		storedClass.getMembers().add(storedMember);
		when(fitnessClassRepository.findById(1L)).thenReturn(storedClass);
		when(memberRepository.findById(2L)).thenReturn(storedMember);
		bookingController.bookMember(fitnessClass, member);
		assertThat(storedClass.getMembers()).containsExactly(storedMember);
		verify(gymView).showError("Member already booked", fitnessClass);
		verify(gymView, never()).memberBooked(any(), any());
	}
	@Test
	public void testBookMemberWhenClassDoesNotExist() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 2);
		fitnessClass.setId(1L);
		Member member = new Member("Alice", "alice@example.com");
		member.setId(2L);
		when(fitnessClassRepository.findById(1L)).thenReturn(null);
		bookingController.bookMember(fitnessClass, member);
		verify(gymView).showError("No existing fitness class", fitnessClass);
		verify(gymView, never()).memberBooked(any(), any());
	}
	
	@Test
	public void testBookMemberWhenMemberDoesNotExist() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 2);
		fitnessClass.setId(1L);
		Member member = new Member("Alice", "alice@example.com");
		member.setId(2L);
		FitnessClass storedClass = new FitnessClass("Yoga", 2);
		storedClass.setId(1L);
		when(fitnessClassRepository.findById(1L)).thenReturn(storedClass);
		when(memberRepository.findById(2L)).thenReturn(null);
		bookingController.bookMember(fitnessClass, member);
		assertThat(storedClass.getMembers()).isEmpty();
		verify(gymView).showError("No existing member", fitnessClass);
		verify(gymView, never()).memberBooked(any(), any());
	}
	
	@Test
	public void testCancelBookingWhenMemberIsBooked() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 2);
		fitnessClass.setId(1L);
		Member member = new Member("Alice", "alice@example.com");
		member.setId(2L);
		FitnessClass storedClass = new FitnessClass("Yoga", 2);
		storedClass.setId(1L);
		Member storedMember = new Member("Alice", "alice@example.com");
		storedMember.setId(2L);
		storedClass.getMembers().add(storedMember);
		when(fitnessClassRepository.findById(1L)).thenReturn(storedClass);
		when(memberRepository.findById(2L)).thenReturn(storedMember);
		bookingController.cancelBooking(fitnessClass, member);
		assertThat(storedClass.getMembers()).isEmpty();
		verify(gymView).bookingCancelled(fitnessClass, member);
	}
	
	@Test
	public void testCancelBookingWhenMemberIsNotBooked() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 2);
		fitnessClass.setId(1L);
		Member member = new Member("Alice", "alice@example.com");
		member.setId(2L);
		FitnessClass storedClass = new FitnessClass("Yoga", 2);
		storedClass.setId(1L);
		Member storedMember = new Member("Alice", "alice@example.com");
		storedMember.setId(2L);
		when(fitnessClassRepository.findById(1L)).thenReturn(storedClass);
		when(memberRepository.findById(2L)).thenReturn(storedMember);
		bookingController.cancelBooking(fitnessClass, member);
		verify(gymView).showError("Member not booked", fitnessClass);
		verify(gymView, never()).bookingCancelled(any(), any());
	}
	
	@Test
	public void testCancelBookingWhenClassDoesNotExist() {
		FitnessClass fitnessClass = new FitnessClass("Yoga", 2);
		fitnessClass.setId(1L);
		Member member = new Member("Alice", "alice@example.com");
		member.setId(2L);
		when(fitnessClassRepository.findById(1L)).thenReturn(null);
		bookingController.cancelBooking(fitnessClass, member);
		verify(gymView).showError("No existing fitness class", fitnessClass);
		verify(gymView, never()).bookingCancelled(any(), any());
	}
	
}