package com.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.model.OrderItem;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
@Transactional
public class OrderItemDao {

    @PersistenceContext
    private EntityManager entityManager;

    public List<OrderItem> findAll() {
        return entityManager.createQuery("FROM OrderItem", OrderItem.class).getResultList();
    }

    public Optional<OrderItem> findById(Long id) {
        OrderItem orderItem = entityManager.find(OrderItem.class, id);
        return orderItem != null ? Optional.of(orderItem) : Optional.empty();
    }

    public void save(OrderItem orderItem) {
        entityManager.persist(orderItem);
    }

    public OrderItem update(OrderItem orderItem) {
        return entityManager.merge(orderItem);
    }

    public void deleteById(Long id) {
        OrderItem orderItem = entityManager.find(OrderItem.class, id);
        if (orderItem != null) {
            entityManager.remove(orderItem);
        }
    }

    // Get all order items by order id
    public List<OrderItem> findByOrderId(Long orderId) {
        return entityManager.createQuery("FROM OrderItem oi WHERE oi.order.id = :orderId", OrderItem.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }
}
