package com.shahzeb.gym.controller;

import java.util.List;

import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;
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

	public void newFitnessClass(FitnessClass fitnessClass) {
		if (fitnessClass.getCapacity() <= 0) {
			gymView.showError("Capacity must be positive", fitnessClass);
			return;
		}
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			fitnessClassRepository.save(fitnessClass);
			return null;
		});
		gymView.fitnessClassAdded(fitnessClass);
	}

	public void deleteFitnessClass(FitnessClass fitnessClass) {
		boolean deleted = transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			if (fitnessClassRepository.findById(fitnessClass.getId()) == null) {
				return false;
			}
			fitnessClassRepository.delete(fitnessClass);
			return true;
		});
		if (deleted) {
			gymView.fitnessClassRemoved(fitnessClass);
		} else {
			gymView.showError("No existing fitness class", fitnessClass);
		}
	}

	public void allMembers() {
		List<Member> members = transactionManager
				.doInTransaction((memberRepository, fitnessClassRepository) -> memberRepository.findAll());
		gymView.showAllMembers(members);
	}

	public void newMember(Member member) {
		transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			memberRepository.save(member);
			return null;
		});
		gymView.memberAdded(member);
	}
	
	public void deleteMember(Member member) {
		boolean deleted = transactionManager.doInTransaction((memberRepository, fitnessClassRepository) -> {
			Member existingMember = memberRepository.findById(member.getId());
			if (existingMember == null) {
				return false;
			}
			for (FitnessClass fitnessClass : fitnessClassRepository.findAll()) {
				fitnessClass.getMembers().remove(existingMember);
			}
			memberRepository.delete(existingMember);
			return true;
		});
		if (deleted) {
			gymView.memberRemoved(member);
		} else {
			gymView.showError("No existing member", member);
		}
	}

}