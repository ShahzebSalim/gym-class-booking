package com.shahzeb.gym.repository;

import java.util.List;

import com.shahzeb.gym.model.FitnessClass;

public interface FitnessClassRepository {

	List<FitnessClass> findAll();

	void save(FitnessClass fitnessClass);

	FitnessClass findById(Long id);

	void delete(FitnessClass fitnessClass);
}