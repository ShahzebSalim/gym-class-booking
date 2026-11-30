package com.shahzeb.gym.view;

import java.util.List;

import com.shahzeb.gym.model.FitnessClass;

public interface GymView {

	void showAllFitnessClasses(List<FitnessClass> fitnessClasses);

	void fitnessClassAdded(FitnessClass fitnessClass);

	void showError(String message, FitnessClass fitnessClass);

	void fitnessClassRemoved(FitnessClass fitnessClass);
}