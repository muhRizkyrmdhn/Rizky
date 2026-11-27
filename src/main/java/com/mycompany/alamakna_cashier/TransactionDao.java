package com.mycompany.alamakna_cashier;

import java.util.List;

public interface TransactionDao {
    void save(Transaction transaction);
    void update(Transaction transaction);
    Transaction findById(Integer id);
    List<Transaction> findAll();
}