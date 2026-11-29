package com.shahzeb.gym.transaction;

public interface TransactionManager {

	<T> T doInTransaction(TransactionCode<T> code);
}