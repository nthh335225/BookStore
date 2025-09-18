package models;

import enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class Order {
    public Long id;
    public Long bookId;
    public int quantity;
    public OrderStatus status;

    public Order() {

    }
}
