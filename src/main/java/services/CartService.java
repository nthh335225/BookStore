package services;

import models.Book;
import models.Cart;
import models.CartItem;
import repositories.ICartRepository;
import repositories.IUserRepository;

import java.util.Optional;

public class CartService {
    private final ICartRepository cartRepository;
    private final IUserRepository userRepository;

    public CartService(ICartRepository cartRepository,  IUserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
    }

    public Cart addToCart(Long userId, Book book, int quantity) {
        validateUser(userId);
        validateQuantity(quantity);

        Cart cart = getUserCart(userId);
        int finalQuantity = calculateFinalQuantity(book, quantity);

        updateCartItems(cart, book, finalQuantity);

        saveCart(cart);

        return cart;
    }

    private void validateUser(Long userId) {
        if (userId == null) {
            throw new IllegalStateException("User must be logged in to add items to cart");
        }

        if (userRepository.findById(userId) == null) {
            throw new IllegalStateException("User with id " + userId + " not found");
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
    }

    private Cart getUserCart(Long userId) {
        return cartRepository.getCart(userId);
    }

    private int calculateFinalQuantity(Book book, int quantity) {
        int available = book.getStockQuantity();
        return Math.min(quantity, available);
    }

    private void updateCartItems(Cart cart, Book book, int finalQuantity) {
        Optional<CartItem> existingItem = cart.getItems()
                .stream()
                .filter(item -> item.getBook().getId().equals(book.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            updateExistingItem(existingItem.get(), finalQuantity, book.getStockQuantity());
        } else {
            addNewItem(cart, book, finalQuantity);
        }
    }

    private void updateExistingItem(CartItem item, int finalQuantity, int available) {
        int newQuantity = Math.min(item.getQuantity() + finalQuantity, available);
        item.setQuantity(newQuantity);
    }

    private void addNewItem(Cart cart, Book book, int finalQuantity) {
        CartItem newItem = new CartItem();
        newItem.setBook(book);
        newItem.setQuantity(finalQuantity);
        cart.getItems().add(newItem);
    }

    private void saveCart(Cart cart) {
        cartRepository.saveCart(cart);
        cartRepository.saveCartItem(cart.getItems());
    }
}
