package org.example.jsonview;

import org.example.jsonview.entity.Order;
import org.example.jsonview.entity.User;
import org.example.jsonview.repository.OrderRepository;
import org.example.jsonview.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserOrderApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    private User savedUser;
    private Order savedOrder;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        userRepository.deleteAll();

        User u = new User();
        u.setName("Test User");
        u.setEmail("test@example.com");
        savedUser = userRepository.save(u);

        Order o = new Order();
        o.setProductName("Widget");
        o.setAmount(new BigDecimal("99.00"));
        o.setStatus("NEW");
        o.setUser(savedUser);
        savedOrder = orderRepository.save(o);
        savedUser.getOrders().add(o);
    }

    @Test
    void listUsers_jsonViewSummary_noOrdersField() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test User"))
                .andExpect(jsonPath("$[0].email").value("test@example.com"))
                .andExpect(jsonPath("$[0].orders").doesNotExist());
    }

    @Test
    void getUser_jsonViewDetails_includesOrders() throws Exception {
        mockMvc.perform(get("/api/users/{id}", savedUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders").isArray())
                .andExpect(jsonPath("$.orders[0].productName").value("Widget"))
                .andExpect(jsonPath("$.orders[0].status").value("NEW"));
    }

    @Test
    void listOrders_jsonViewSummary_noStatus() throws Exception {
        mockMvc.perform(get("/api/users/{userId}/orders", savedUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productName").value("Widget"))
                .andExpect(jsonPath("$[0].status").doesNotExist());
    }

    @Test
    void getOrder_jsonViewDetails_hasStatusAndUserId() throws Exception {
        mockMvc.perform(get("/api/users/{userId}/orders/{orderId}", savedUser.getId(), savedOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.userId").value(savedUser.getId().intValue()));
    }

    @Test
    void getUser_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void createUser_invalidEmail_returns400() throws Exception {
        String body = "{\"name\":\"X\",\"email\":\"not-an-email\"}";
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void createUser_valid_returns201() throws Exception {
        String body = "{\"name\":\"New\",\"email\":\"new@example.com\"}";
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new@example.com"));
    }

    @Test
    void updateUser_returns200() throws Exception {
        String body = "{\"name\":\"Updated\",\"email\":\"updated@example.com\"}";
        mockMvc.perform(put("/api/users/{id}", savedUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void deleteUser_returns204() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", savedUser.getId()))
                .andExpect(status().isNoContent());
    }
}
