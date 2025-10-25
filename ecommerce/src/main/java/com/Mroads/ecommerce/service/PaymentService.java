package com.Mroads.ecommerce.service;



import com.Mroads.ecommerce.Repository.PaymentRepository;
import com.Mroads.ecommerce.model.Order;
import com.Mroads.ecommerce.model.Payment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderService orderService;

    public Payment processPayment(Long orderId, String paymentMethod) {
        Order order = orderService.getOrderById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Check if payment already exists
        if (paymentRepository.findByOrderId(orderId).isPresent()) {
            throw new RuntimeException("Payment already exists for this order");
        }

        // Create payment
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setTransactionId(generateTransactionId());
        
        // Simulate payment processing
        boolean paymentSuccess = simulatePaymentGateway(paymentMethod);
        
        if (paymentSuccess) {
            payment.setStatus(Payment.PaymentStatus.PAID);
            payment.setPaymentDate(LocalDateTime.now());
            
            // Update order status
            order.setStatus(Order.OrderStatus.CONFIRMED);
        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
        }

        Payment savedPayment = paymentRepository.save(payment);
        return savedPayment;
    }

    public Optional<Payment> getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public Optional<Payment> getPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId);
    }

    public Payment updatePaymentStatus(Long paymentId, Payment.PaymentStatus status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(status);
        
        if (status == Payment.PaymentStatus.PAID) {
            payment.setPaymentDate(LocalDateTime.now());
            
            // Update order status
            Order order = payment.getOrder();
            order.setStatus(Order.OrderStatus.CONFIRMED);
        }

        return paymentRepository.save(payment);
    }

    public List<Payment> getPaymentsByStatus(Payment.PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }

    private String generateTransactionId() {
        return "TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private boolean simulatePaymentGateway(String paymentMethod) {
        // Simulate payment gateway processing
        try {
            Thread.sleep(1000); // Simulate processing time
            return Math.random() > 0.1; // 90% success rate for simulation
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}