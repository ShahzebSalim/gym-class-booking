package com.shahzeb.gym.repository.jpa;

import java.util.List;

import com.shahzeb.gym.model.Member;
import com.shahzeb.gym.repository.MemberRepository;

import jakarta.persistence.EntityManager;

public class JpaMemberRepository implements MemberRepository {

	private EntityManager entityManager;

	public JpaMemberRepository(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	@Override
	public List<Member> findAll() {
		return entityManager.createQuery("SELECT m FROM Member m", Member.class).getResultList();
	}

	@Override
	public void save(Member member) {
		entityManager.persist(member);
	}

	@Override
	public Member findById(Long id) {
		return entityManager.find(Member.class, id);
	}

	@Override
	public void delete(Member member) {
		entityManager.remove(entityManager.merge(member));
	}
}