package com.Controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dao.StoreDao;
import com.model.Store;

@RestController
@RequestMapping("/api/stores")
@CrossOrigin(origins = "http://localhost:8080")
public class StoreController {

    @Autowired
    private StoreDao storeDao;

    // Get all stores (admin and user)
    @GetMapping("/")
    public ResponseEntity<List<Store>> getAllStores() {
        List<Store> stores = storeDao.findAll();
        return ResponseEntity.ok(stores);
    }

    // Get store by id (admin and user)
    @GetMapping("/{storeId}")
    public ResponseEntity<?> getStoreById(@PathVariable Long storeId) {
        Optional<Store> store = storeDao.findById(storeId);
        if (store.isPresent()) {
            return ResponseEntity.ok(store.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Store not found.");
        }
    }

    // Add new store (admin only)
    @PostMapping("/")
    public ResponseEntity<Store> addStore(@RequestBody Store store) {
        Store savedStore = storeDao.save(store);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStore);
    }

    // Update store details (admin only)
    @PutMapping("/")
    public ResponseEntity<?> updateStore(@RequestBody Store store) {
        if (store.getId() == null) {
            return ResponseEntity.badRequest().body("Store ID is required.");
        }
        Optional<Store> existingStore = storeDao.findById(store.getId());
        if (existingStore.isPresent()) {
            Store updatedStore = storeDao.save(store);
            return ResponseEntity.ok(updatedStore);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Store not found.");
        }
    }

    // Delete store by id (admin only)
    @DeleteMapping("/{storeId}")
    public ResponseEntity<String> deleteStore(@PathVariable Long storeId) {
        Optional<Store> existingStore = storeDao.findById(storeId);
        if (existingStore.isPresent()) {
            storeDao.deleteById(storeId);
            return ResponseEntity.ok("Store deleted successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Store not found.");
        }
    }
}
