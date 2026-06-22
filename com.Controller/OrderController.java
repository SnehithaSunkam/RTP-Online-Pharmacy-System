package com.Controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.Service.EmailService;
import com.dao.OrderDao;
import com.dao.UserDao;
import com.model.Order;
import com.model.User;
@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderDao orderDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private EmailService emailService;

    // 1. Place a new order (User)
    @PostMapping("/place")
    public ResponseEntity<Order> placeOrder(@RequestParam Long userId, @RequestBody Order order) {
        User user = userDao.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (!"USER".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        order.setUser(user);
        orderDao.save(order);  // save returns void

        String subject = "Order Placed Successfully";
        String body = "Hi " + user.getName() + ",\n\nYour order (ID: " + order.getOrderId() + ") has been placed successfully.";
        emailService.sendSimpleEmail(user.getEmail(), subject, body);

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // 2. Get orders for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getUserOrders(@PathVariable Long userId) {
        User user = userDao.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (!"USER".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<Order> orders = orderDao.findByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    // 3. Get all orders (Admin)
    @GetMapping("/all")
    public ResponseEntity<List<Order>> getAllOrders(@RequestParam Long adminId) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<Order> allOrders = orderDao.findAll();
        return ResponseEntity.ok(allOrders);
    }

    // 4. Update order (Admin)
    @PutMapping("/update")
    public ResponseEntity<Order> updateOrder(@RequestParam Long adminId, @RequestBody Order order) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Order existingOrder = orderDao.findById(order.getOrderId()).orElse(null);
        if (existingOrder == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        String oldStatus = existingOrder.getStatus();

        existingOrder.setStatus(order.getStatus());
        existingOrder.setTotalAmount(order.getTotalAmount());
        existingOrder.setOrderItems(order.getOrderItems());

        orderDao.save(existingOrder);  // save returns void

        if (!"DELIVERED".equalsIgnoreCase(oldStatus) && "DELIVERED".equalsIgnoreCase(existingOrder.getStatus())) {
            User user = existingOrder.getUser();
            String subject = "Order Delivered";
            String body = "Hi " + user.getName() + ",\n\nYour order (ID: " + existingOrder.getOrderId() + ") has been delivered.";
            emailService.sendSimpleEmail(user.getEmail(), subject, body);
        }

        return ResponseEntity.ok(existingOrder);
    }

    // 5. Delete order (Admin)
    @DeleteMapping("/delete/{orderId}")
    public ResponseEntity<String> deleteOrder(@PathVariable Long orderId, @RequestParam Long adminId) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found");
        }
        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admin can delete orders.");
        }

        orderDao.deleteById(orderId);
        return ResponseEntity.ok("Order deleted successfully.");
    }
}
