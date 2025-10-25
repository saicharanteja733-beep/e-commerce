package com.Mroads.ecommerce.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Mroads.ecommerce.model.Order;



@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
	 List<Order> findByUserId(Long userId);
	    List<Order> findByStatus(Order.OrderStatus status);
	    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);
}