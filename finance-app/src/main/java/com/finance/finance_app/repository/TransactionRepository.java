package com.finance.finance_app.repository;

import com.finance.finance_app.model.Transaction;
import com.finance.finance_app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUser(User user);
}