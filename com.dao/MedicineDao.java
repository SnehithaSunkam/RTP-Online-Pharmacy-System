package com.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.model.Medicine;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
@Transactional
public class MedicineDao {

    @PersistenceContext
    private EntityManager entityManager;

    public List<Medicine> findAll() {
        return entityManager.createQuery("FROM Medicine", Medicine.class).getResultList();
    }

    public Optional<Medicine> findById(Long id) {
        Medicine medicine = entityManager.find(Medicine.class, id);
        return medicine != null ? Optional.of(medicine) : Optional.empty();
    }

    public void save(Medicine medicine) {
        entityManager.persist(medicine);
    }

    // Add this update method
    public Medicine update(Medicine medicine) {
        return entityManager.merge(medicine);
    }

    public void deleteById(Long id) {
        Medicine medicine = entityManager.find(Medicine.class, id);
        if (medicine != null) {
            entityManager.remove(medicine);
        }
    }
}
