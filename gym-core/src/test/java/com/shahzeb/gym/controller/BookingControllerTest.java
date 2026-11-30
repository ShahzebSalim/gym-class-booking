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

import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import com.shahzeb.gym.model.FitnessClass;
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
}