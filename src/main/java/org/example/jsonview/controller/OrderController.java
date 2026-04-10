package org.example.jsonview.controller;

import com.fasterxml.jackson.annotation.JsonView;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.jsonview.entity.Order;
import org.example.jsonview.service.OrderService;
import org.example.jsonview.view.Views;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @JsonView(Views.OrderSummary.class)
    public List<Order> listOrders(@PathVariable Long userId) {
        return orderService.findByUserId(userId);
    }

    @GetMapping("/{orderId}")
    @JsonView(Views.OrderDetails.class)
    public Order getOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        return orderService.findByUserAndOrderId(userId, orderId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @JsonView(Views.OrderDetails.class)
    public Order createOrder(@PathVariable Long userId, @Valid @RequestBody Order order) {
        return orderService.create(userId, order);
    }

    @PutMapping("/{orderId}")
    @JsonView(Views.OrderDetails.class)
    public Order updateOrder(
            @PathVariable Long userId,
            @PathVariable Long orderId,
            @Valid @RequestBody Order order) {
        return orderService.update(userId, orderId, order);
    }

    @DeleteMapping("/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        orderService.delete(userId, orderId);
    }
}