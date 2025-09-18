package models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class Cart {
    public Long id;
    public Long userId;
    public List<CartItem> items;

    public Cart() {
        items = new ArrayList<>();
    }
}