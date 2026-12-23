package com.shahzeb.gym.repository;

import java.util.List;

import com.shahzeb.gym.model.Member;

public interface MemberRepository {

	List<Member> findAll();

	void save(Member member);

	Member findById(Long id);

	void delete(Member member);
}