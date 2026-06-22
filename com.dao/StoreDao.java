package com.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.model.Store;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class StoreDao {

    @PersistenceContext
    private EntityManager entityManager;

    // Get all stores
    public List<Store> findAll() {
        return entityManager.createQuery("FROM Store", Store.class).getResultList();
    }

    // Find store by id
    public Optional<Store> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Store.class, id));
    }

    // Save or update store
    public Store save(Store store) {
        if (store.getId() == null) {
            entityManager.persist(store);
            return store;
        } else {
            return entityManager.merge(store);
        }
    }

    // Delete store by id
    public void deleteById(Long id) {
        Store store = entityManager.find(Store.class, id);
        if (store != null) {
            entityManager.remove(store);
        }
    }
}
