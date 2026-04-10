package org.example.jsonview.service;

import org.example.jsonview.entity.Order;

import java.util.List;

public interface OrderService {

    List<Order> findByUserId(Long userId);

    Order findByUserAndOrderId(Long userId, Long orderId);

    Order create(Long userId, Order order);

    Order update(Long userId, Long orderId, Order order);

    void delete(Long userId, Long orderId);
}