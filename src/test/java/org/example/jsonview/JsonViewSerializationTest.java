package org.example.jsonview;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.jsonview.entity.Order;
import org.example.jsonview.entity.User;
import org.example.jsonview.view.Views;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonViewSerializationTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void userSummary_doesNotIncludeOrders() throws Exception {
        User user = sampleUserWithOrder();

        String json = mapper.writerWithView(Views.UserSummary.class).writeValueAsString(user);

        assertThat(json).contains("Alice");
        assertThat(json).contains("alice@mail.com");
        assertThat(json).doesNotContain("orders");
    }

    @Test
    void userDetails_includesOrdersWithNestedFields() throws Exception {
        User user = sampleUserWithOrder();

        String json = mapper.writerWithView(Views.UserDetails.class).writeValueAsString(user);

        assertThat(json).contains("orders");
        assertThat(json).contains("Book");
        assertThat(json).contains("PAID");
    }

    @Test
    void orderSummary_excludesStatusAndUserId() throws Exception {
        Order order = sampleOrder();

        String json = mapper.writerWithView(Views.OrderSummary.class).writeValueAsString(order);

        assertThat(json).contains("Notebook");
        assertThat(json).doesNotContain("status");
        assertThat(json).doesNotContain("userId");
    }

    @Test
    void orderDetails_includesStatusAndUserId() throws Exception {
        Order order = sampleOrder();

        String json = mapper.writerWithView(Views.OrderDetails.class).writeValueAsString(order);

        assertThat(json).contains("SHIPPED");
        assertThat(json).contains("userId");
        assertThat(json).contains("42");
    }

    private static User sampleUserWithOrder() {
        User user = new User();
        user.setId(7L);
        user.setName("Alice");
        user.setEmail("alice@mail.com");

        Order order = new Order();
        order.setId(100L);
        order.setProductName("Book");
        order.setAmount(new BigDecimal("19.99"));
        order.setStatus("PAID");
        order.setUser(user);

        user.setOrders(List.of(order));
        return user;
    }

    private static Order sampleOrder() {
        User user = new User();
        user.setId(42L);
        user.setName("Bob");
        user.setEmail("bob@mail.com");

        Order order = new Order();
        order.setId(5L);
        order.setProductName("Notebook");
        order.setAmount(new BigDecimal("12.50"));
        order.setStatus("SHIPPED");
        order.setUser(user);
        return order;
    }
}
