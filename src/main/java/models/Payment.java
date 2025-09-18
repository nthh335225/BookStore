package models;

import enums.PaymentMethod;
import enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class Payment {
    public Long id;
    public Order order;
    public PaymentMethod method;
    public double amount;
    public PaymentStatus status;

    // getters và setters
}
