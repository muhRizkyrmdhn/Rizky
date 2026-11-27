package com.mycompany.alamakna_cashier;

import java.util.List;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class TransactionDaoImpl implements TransactionDao {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public void save(Transaction transaction) {
        sessionFactory.getCurrentSession().merge(transaction);
    }

    @Override
    public void update(Transaction transaction) {
        sessionFactory.getCurrentSession().merge(transaction);
    }

    @Override
    public Transaction findById(Integer id) {
        return sessionFactory.getCurrentSession().get(Transaction.class, id);
    }

    @Override
    public List<Transaction> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Transaction ORDER BY id DESC", Transaction.class)
                .list();
    }
}