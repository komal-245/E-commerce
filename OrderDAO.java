package com.shop.dao;

import com.shop.model.Order;
import com.shop.model.OrderItem;
import com.shop.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class OrderDAO {

    /** Save order along with its items */
    public void save(Order order) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(order);
            for (OrderItem item : order.getItems()) {
                item.setOrder(order);
                session.persist(item);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /** Get all orders for a specific user */
    public List<Order> findByUserId(int userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Order o WHERE o.user.id = :uid ORDER BY o.createdAt DESC", Order.class)
                    .setParameter("uid", userId)
                    .list();
        }
    }

    /** Admin: get all orders */
    public List<Order> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Order o ORDER BY o.createdAt DESC", Order.class).list();
        }
    }

    /** Get single order with items eagerly loaded */
    public Order findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id", Order.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }
}
