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

import com.dao.OrderDao;
import com.dao.OrderItemDao;
import com.dao.UserDao;
import com.model.Order;
import com.model.OrderItem;
import com.model.User;
@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/orderItem")
public class OrderItemController {

    @Autowired
    private OrderItemDao orderItemDao;

    @Autowired
    private OrderDao orderDao;

    @Autowired
    private UserDao userDao;

    // 1. Add an order item (usually admin or system)
    @PostMapping("/add")
    public OrderItem addOrderItem(@RequestParam Long orderId, @RequestBody OrderItem orderItem) {
        Order order = orderDao.findById(orderId).orElse(null);
        if (order != null) {
            orderItem.setOrder(order);
            orderItemDao.save(orderItem);
            return orderItem;
        } else {
            throw new RuntimeException("Order not found.");
        }
    }

    // 2. Get all order items for an order
    @GetMapping("/order/{orderId}")
    public List<OrderItem> getOrderItemsByOrder(@PathVariable Long orderId) {
        return orderItemDao.findByOrderId(orderId);
    }

    // 3. Update order item (admin only)
    @PutMapping("/update")
    public OrderItem updateOrderItem(@RequestParam Long adminId, @RequestBody OrderItem orderItem) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin != null && "ADMIN".equalsIgnoreCase(admin.getRole())) {
            return orderItemDao.update(orderItem);
        } else {
            throw new RuntimeException("Only admin can update order items.");
        }
    }

    // 4. Delete order item (admin only)
    @DeleteMapping("/delete/{orderItemId}")
    public String deleteOrderItem(@PathVariable Long orderItemId, @RequestParam Long adminId) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin != null && "ADMIN".equalsIgnoreCase(admin.getRole())) {
            orderItemDao.deleteById(orderItemId);
            return "Order item deleted successfully.";
        } else {
            throw new RuntimeException("Only admin can delete order items.");
        }
    }

    // 5. Get all order items (admin only)
    @GetMapping("/all")
    public List<OrderItem> getAllOrderItems(@RequestParam Long adminId) {
        User admin = userDao.findById(adminId).orElse(null);
        if (admin != null && "ADMIN".equalsIgnoreCase(admin.getRole())) {
            return orderItemDao.findAll();
        } else {
            throw new RuntimeException("Only admin can view all order items.");
        }
    }
}
