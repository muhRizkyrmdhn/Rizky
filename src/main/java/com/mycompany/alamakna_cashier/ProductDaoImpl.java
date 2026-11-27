package com.mycompany.alamakna_cashier;

import java.util.List;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ProductDaoImpl implements ProductDao {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public void save(Product product) {
        sessionFactory.getCurrentSession().persist(product);
    }

    @Override
    public void update(Product product) {
        sessionFactory.getCurrentSession().merge(product);
    }

    @Override
    public void delete(Integer id) {
        Product p = findById(id);
        if (p != null) {
            sessionFactory.getCurrentSession().remove(p);
        }
    }

    @Override
    public Product findById(Integer id) {
        return sessionFactory.getCurrentSession().get(Product.class, id);
    }

    @Override
    public List<Product> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Product ORDER BY id DESC", Product.class)
                .list();
    }

    @Override
    public List<Product> findAvailableProducts() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Product WHERE available = true AND stock > 0 ORDER BY id DESC", Product.class)
                .list();
    }
}