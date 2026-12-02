package com.shahzeb.gym.repository.jpa;

import java.util.List;

import com.shahzeb.gym.model.FitnessClass;
import com.shahzeb.gym.repository.FitnessClassRepository;

import jakarta.persistence.EntityManager;

public class JpaFitnessClassRepository implements FitnessClassRepository {

	private EntityManager entityManager;

	public JpaFitnessClassRepository(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	@Override
	public List<FitnessClass> findAll() {
		return entityManager.createQuery("SELECT f FROM FitnessClass f", FitnessClass.class).getResultList();
	}

	@Override
	public void save(FitnessClass fitnessClass) {
		entityManager.persist(fitnessClass);
	}

	@Override
	public FitnessClass findById(Long id) {
		return entityManager.find(FitnessClass.class, id);
	}

	@Override
	public void delete(FitnessClass fitnessClass) {
		entityManager.remove(entityManager.merge(fitnessClass));
	}
}