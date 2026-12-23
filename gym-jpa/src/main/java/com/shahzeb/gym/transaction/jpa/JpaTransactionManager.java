package com.shahzeb.gym.transaction.jpa;

import com.shahzeb.gym.repository.jpa.JpaFitnessClassRepository;
import com.shahzeb.gym.repository.jpa.JpaMemberRepository;
import com.shahzeb.gym.transaction.TransactionCode;
import com.shahzeb.gym.transaction.TransactionManager;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

public class JpaTransactionManager implements TransactionManager {

	private EntityManagerFactory entityManagerFactory;

	public JpaTransactionManager(EntityManagerFactory entityManagerFactory) {
		this.entityManagerFactory = entityManagerFactory;
	}

	@Override
	public <T> T doInTransaction(TransactionCode<T> code) {
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		try {
			entityManager.getTransaction().begin();
			T result = code.apply(new JpaMemberRepository(entityManager), new JpaFitnessClassRepository(entityManager));
			entityManager.getTransaction().commit();
			return result;
		} catch (RuntimeException e) {
			entityManager.getTransaction().rollback();
			throw e;
		} finally {
			entityManager.close();
		}
	}
}