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

import com.dao.AddressDao;
import com.dao.UserDao;
import com.model.Address;
import com.model.User;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressDao addressDao;

    @Autowired
    private UserDao userDao;

    // 1. Add address (Only for User)
    @PostMapping("/add")
    public Address addAddress(@RequestParam Long userId, @RequestBody Address address) {
        User user = userDao.findById(userId).orElse(null);
        if (user != null && "USER".equalsIgnoreCase(user.getRole())) {
            address.setUser(user);
            addressDao.save(address);
            return address;
        } else {
            throw new RuntimeException("Only users can add addresses.");
        }
    }

    // 2. Get addresses by userId (Only for that user)
    @GetMapping("/user/{userId}")
    public List<Address> getUserAddresses(@PathVariable Long userId) {
        User user = userDao.findById(userId).orElse(null);
        if (user != null && "USER".equalsIgnoreCase(user.getRole())) {
            return addressDao.findByUserId(userId);
        } else {
            throw new RuntimeException("User not found or not authorized.");
        }
    }

    // 3. Update address (Only by the User who owns it)
    @PutMapping("/update")
    public Address updateAddress(@RequestParam Long userId, @RequestBody Address updatedAddress) {
        User user = userDao.findById(userId).orElse(null);
        Address existing = addressDao.findById(updatedAddress.getId()).orElse(null);

        if (user != null && "USER".equalsIgnoreCase(user.getRole())
                && existing != null && existing.getUser().getId().equals(userId)) {
            updatedAddress.setUser(user);
            addressDao.save(updatedAddress);  // save() handles update
            return updatedAddress;
        } else {
            throw new RuntimeException("Not authorized to update this address.");
        }
    }

    // 4. Delete address (Only by the User who owns it)
    @DeleteMapping("/delete/{addressId}")
    public String deleteAddress(@PathVariable Long addressId, @RequestParam Long userId) {
        Address address = addressDao.findById(addressId).orElse(null);
        if (address != null && address.getUser().getId().equals(userId)) {
            addressDao.deleteById(addressId);
            return "Address deleted successfully.";
        } else {
            throw new RuntimeException("Not authorized to delete this address.");
        }
    }

    // 5. View all addresses (Only Admin)
    @GetMapping("/all")
    public List<Address> getAllAddresses(@RequestParam Long adminId) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin != null && "ADMIN".equalsIgnoreCase(admin.getRole())) {
            return addressDao.findAll();
        } else {
            throw new RuntimeException("Only admin can view all addresses.");
        }
    }
}
