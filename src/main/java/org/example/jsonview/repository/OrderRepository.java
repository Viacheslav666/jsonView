package org.example.jsonview.repository;

import org.example.jsonview.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser_IdOrderByIdAsc(Long userId);

    Optional<Order> findByIdAndUser_Id(Long orderId, Long userId);
}