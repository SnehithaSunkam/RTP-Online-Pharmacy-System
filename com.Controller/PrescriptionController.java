package com.Controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dao.PrescriptionDao;
import com.dao.UserDao;
import com.model.Prescription;
import com.model.User;
@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/prescription")
public class PrescriptionController {

    @Autowired
    private PrescriptionDao prescriptionDao;

    @Autowired
    private UserDao userDao;


    @GetMapping("/admin/getAllPrescriptions")
    public List<Prescription> getAllPrescriptions() {
        return prescriptionDao.findAll();
    }

    @GetMapping("/admin/getPrescriptionById/{id}")
    public Prescription getPrescriptionById(@PathVariable Long id) {
        Optional<Prescription> prescription = prescriptionDao.findById(id);
        return prescription.orElse(null);
    }

    @DeleteMapping("/admin/deletePrescription/{id}")
    public void deletePrescription(@PathVariable Long id) {
        prescriptionDao.deleteById(id);
    }


    @PostMapping("/user/addPrescription/{userId}")
    public Prescription addPrescription(@PathVariable Long userId, @RequestBody Prescription prescription) {
        Optional<User> user = userDao.findById(userId);
        if (user.isPresent()) {
            prescription.setUser(user.get());
            return prescriptionDao.save(prescription);
        }
        return null;
    }

    @PutMapping("/user/updatePrescription/{userId}")
    public Prescription updatePrescription(@PathVariable Long userId, @RequestBody Prescription prescription) {
        Optional<User> user = userDao.findById(userId);
        if (user.isPresent()) {
            prescription.setUser(user.get());
            return prescriptionDao.save(prescription);
        }
        return null;
    }

    @GetMapping("/user/getPrescriptionsByUser/{userId}")
    public List<Prescription> getPrescriptionsByUser(@PathVariable Long userId) {
        return prescriptionDao.findByUserId(userId);
    }
}
