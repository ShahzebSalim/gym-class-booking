package com.shahzeb.gym.transaction;

import java.util.function.BiFunction;

import com.shahzeb.gym.repository.FitnessClassRepository;
import com.shahzeb.gym.repository.MemberRepository;

@FunctionalInterface
public interface TransactionCode<T> extends BiFunction<MemberRepository, FitnessClassRepository, T> {

}