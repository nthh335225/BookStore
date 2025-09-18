package repositories;

import models.Cart;
import models.CartItem;

import java.util.List;

public interface ICartRepository {
    public Cart getCart(Long userId);
    public void saveCart(Cart cart);

    public void saveCartItem(List<CartItem> cartItem);
}
