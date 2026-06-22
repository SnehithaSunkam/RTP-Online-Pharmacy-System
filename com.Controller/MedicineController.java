package com.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dao.MedicineDao;
import com.dao.UserDao;
import com.model.Medicine;
import com.model.User;
@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/medicine")
public class MedicineController {

    @Autowired
    private MedicineDao medicineDao;

    @Autowired
    private UserDao userDao;

    // 1. Add medicine (Admin only)
    @PostMapping("/add")
    public Medicine addMedicine(@RequestParam Long adminId, @RequestBody Medicine medicine) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin != null && "ADMIN".equalsIgnoreCase(admin.getRole())) {
            medicineDao.save(medicine);
            return medicine;
        } else {
            throw new RuntimeException("Only admin can add medicines.");
        }
    }

    // 2. Get all medicines (User/Admin)
    @GetMapping("/all")
    public List<Medicine> getAllMedicines(@RequestParam Long userId) {
        User user = userDao.findById(userId).orElse(null);
        if (user != null) {
            return medicineDao.findAll();
        } else {
            throw new RuntimeException("User not found.");
        }
    }

    // 3. Get medicine by id (User/Admin)
    @GetMapping("/{medicineId}")
    public Medicine getMedicineById(@PathVariable Long medicineId, @RequestParam Long userId) {
        User user = userDao.findById(userId).orElse(null);
        if (user != null) {
            return medicineDao.findById(medicineId).orElse(null);
        } else {
            throw new RuntimeException("User not found.");
        }
    }

    // 4. Update medicine (Admin only)
    @PutMapping("/update")
    public Medicine updateMedicine(@RequestParam Long adminId, @RequestBody Medicine updatedMedicine) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin != null && "ADMIN".equalsIgnoreCase(admin.getRole())) {
            return medicineDao.update(updatedMedicine);
        } else {
            throw new RuntimeException("Only admin can update medicines.");
        }
    }

    // 5. Delete medicine (Admin only)
    @DeleteMapping("/delete/{medicineId}")
    public String deleteMedicine(@PathVariable Long medicineId, @RequestParam Long adminId) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin != null && "ADMIN".equalsIgnoreCase(admin.getRole())) {
            medicineDao.deleteById(medicineId);
            return "Medicine deleted successfully.";
        } else {
            throw new RuntimeException("Only admin can delete medicines.");
        }
    }
}
