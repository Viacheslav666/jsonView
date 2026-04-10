package org.example.jsonview.service;

import lombok.RequiredArgsConstructor;
import org.example.jsonview.entity.Order;
import org.example.jsonview.entity.User;
import org.example.jsonview.exception.ResourceNotFoundException;
import org.example.jsonview.repository.OrderRepository;
import org.example.jsonview.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUserId(Long userId) {
        ensureUserExists(userId);
        return orderRepository.findByUser_IdOrderByIdAsc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Order findByUserAndOrderId(Long userId, Long orderId) {
        return orderRepository.findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: orderId=%d, userId=%d".formatted(orderId, userId)));
    }

    @Override
    @Transactional
    public Order create(Long userId, Order order) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        order.setId(null);
        order.setUser(user);
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Order update(Long userId, Long orderId, Order order) {
        Order existing = findByUserAndOrderId(userId, orderId);
        existing.setProductName(order.getProductName());
        existing.setAmount(order.getAmount());
        existing.setStatus(order.getStatus());
        return orderRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long orderId) {
        Order existing = findByUserAndOrderId(userId, orderId);
        orderRepository.delete(existing);
    }

    private void ensureUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found: " + userId);
        }
    }
}
