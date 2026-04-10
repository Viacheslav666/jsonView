package org.example.jsonview.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.jsonview.view.Views;

import java.math.BigDecimal;

@Entity
@Table(name = "shop_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonView({Views.UserDetails.class, Views.OrderSummary.class, Views.OrderDetails.class})
    private Long id;

    @NotBlank
    @JsonView({Views.UserDetails.class, Views.OrderSummary.class, Views.OrderDetails.class})
    private String productName;

    @NotNull
    @Positive
    @JsonView({Views.UserDetails.class, Views.OrderSummary.class, Views.OrderDetails.class})
    private BigDecimal amount;

    @NotBlank
    @JsonView({Views.UserDetails.class, Views.OrderDetails.class})
    private String status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @JsonView(Views.OrderDetails.class)
    public Long getUserId() {
        return user == null ? null : user.getId();
    }
}