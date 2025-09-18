package models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class CartItem {
    public Long id;
    public Book book;
    public int quantity;

    public CartItem() {}
}
