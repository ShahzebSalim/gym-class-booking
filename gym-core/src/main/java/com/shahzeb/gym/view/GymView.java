package com.shahzeb.gym.view;

import java.util.List;

import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.model.Member;

public interface GymView {

	void showAllFitnessClasses(List<FitnessClass> fitnessClasses);

	void fitnessClassAdded(FitnessClass fitnessClass);

	void showError(String message, FitnessClass fitnessClass);

	void fitnessClassRemoved(FitnessClass fitnessClass);

	void showAllMembers(List<Member> members);

	void memberAdded(Member member);
	
	void memberRemoved(Member member);
	
	void showError(String message, Member member);
	
	void memberBooked(FitnessClass fitnessClass, Member member);
	
	void bookingCancelled(FitnessClass fitnessClass, Member member);
}