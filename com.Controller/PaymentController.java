package com.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

import com.dao.OrderDao;
import com.dao.PaymentDao;
import com.model.Order;
import com.model.Payment;

@RestController
@RequestMapping("/")
@CrossOrigin(origins = "http://localhost:8080")
public class PaymentController {

    @Autowired
    private PaymentDao paymentDao;

    @Autowired
    private OrderDao orderDao;

    // ========== USER ENDPOINTS ==========

    @GetMapping("/user/payments/{userId}")
    public ResponseEntity<List<Payment>> getAllPaymentsByUserId(@PathVariable Long userId) {
        List<Payment> payments = paymentDao.findAllByOrder_UserId(userId);
        return payments.isEmpty()
                ? ResponseEntity.status(HttpStatus.NOT_FOUND).body(null)
                : ResponseEntity.ok(payments);
    }

    @PostMapping("/user/payments/initiate")
    public ResponseEntity<Map<String, String>> initiatePayment(@RequestBody Payment paymentRequest) {
        Map<String, String> response = new HashMap<>();

        if (paymentRequest.getOrder() == null || paymentRequest.getOrder().getOrderId() == null) {
            response.put("status", "error");
            response.put("message", "Order ID is required.");
            return ResponseEntity.badRequest().body(response);
        }

        Optional<Order> orderOptional = orderDao.findById(paymentRequest.getOrder().getOrderId());
        if (orderOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Order not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Order order = orderOptional.get();

        Optional<Payment> existingPayment = paymentDao.findByOrder(order);
        if (existingPayment.isPresent()) {
            response.put("status", "error");
            response.put("message", "Payment already initiated for this order.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        // Use order amount from DB
        double amount = order.getTotalAmount();
        paymentRequest.setAmount(amount);
        paymentRequest.setOrder(order);
        paymentDao.save(paymentRequest);

        String redirectUrl = generatePaymentUrl(paymentRequest, amount);
        response.put("status", "success");
        response.put("amount", String.valueOf(amount));
        response.put("redirectUrl", redirectUrl);

        return ResponseEntity.ok(response);
    }

    // ========== ADMIN ENDPOINTS ==========

    @GetMapping("/admin/payments")
    public ResponseEntity<List<Payment>> getAllPayments() {
        List<Payment> payments = paymentDao.findAll();
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/admin/payments/{paymentId}")
    public ResponseEntity<?> getPaymentById(@PathVariable Long paymentId) {
        Optional<Payment> payment = paymentDao.findById(paymentId);
        return payment.<ResponseEntity<?>>map(p -> ResponseEntity.ok(p))
                      .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment not found."));
    }

    @PutMapping("/admin/payments")
    public ResponseEntity<?> updatePayment(@RequestBody Payment paymentRequest) {
        if (paymentRequest.getPaymentId() == null) {
            return ResponseEntity.badRequest().body("Payment ID is required.");
        }

        Optional<Payment> existingPayment = paymentDao.findById(paymentRequest.getPaymentId());
        if (existingPayment.isPresent()) {
            Payment updatedPayment = paymentDao.save(paymentRequest);
            return ResponseEntity.ok(updatedPayment);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment not found.");
        }
    }

    @DeleteMapping("/admin/payments/{paymentId}")
    public ResponseEntity<String> deletePayment(@PathVariable Long paymentId) {
        Optional<Payment> payment = paymentDao.findById(paymentId);
        if (payment.isPresent()) {
            paymentDao.deleteById(paymentId);
            return ResponseEntity.ok("Payment deleted successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment not found.");
        }
    }

    // ========== COMMON HELPER ==========

    private String generatePaymentUrl(Payment payment, double amount) {
        if (payment.getPaymentMode() == null) {
            return "/payment-default";
        }
        switch (payment.getPaymentMode()) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                return "https://payment-gateway.com/card";
            case UPI:
                return "upi://pay?pa=yourupi@bank&pn=PharmacyApp&am=" + amount + "&cu=INR";
            case NET_BANKING:
                return "https://payment-gateway.com/netbanking";
            case WALLET:
                return "https://payment-gateway.com/wallet";
            case CASH_ON_DELIVERY:
                return "COD Confirmed - No online payment needed.";
            default:
                return "/payment-default";
        }
    }
}
