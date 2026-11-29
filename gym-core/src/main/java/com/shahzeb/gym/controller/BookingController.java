package com.shahzeb.gym.controller;

import java.util.List;

import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.transaction.TransactionManager;
import com.shahzeb.gym.view.GymView;

public class BookingController {

	private GymView gymView;
	private TransactionManager transactionManager;

	public BookingController(GymView gymView, TransactionManager transactionManager) {
		this.gymView = gymView;
		this.transactionManager = transactionManager;
	}

	public void allFitnessClasses() {
		List<FitnessClass> fitnessClasses = transactionManager
				.doInTransaction((memberRepository, fitnessClassRepository) -> fitnessClassRepository.findAll());
		gymView.showAllFitnessClasses(fitnessClasses);
	}
}