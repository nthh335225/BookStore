package services;

import models.Book;
import models.Cart;
import models.CartItem;
import models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import repositories.ICartRepository;
import repositories.IUserRepository;

import java.util.ArrayList;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class CartServiceTest {
    // Hằng số dùng chung, tránh lặp lại trong các test case
    private static final long USER_ID = 1L;
    private static final String USERNAME = "hanh";
    private static final String BOOK_TITLE = "Clean Code";
    private static final int BOOK_STOCK = 5;

    // Mock dependencies
    private final ICartRepository cartRepository = mock(ICartRepository.class);
    private final IUserRepository userRepository = mock(IUserRepository.class);

    // Service cần test
    private CartService cartService = new CartService(cartRepository, userRepository);

    // Test data
    private Cart cart;
    private Book book;
    private User user;

    @BeforeEach
    void setUp() {
        // Giỏ hàng rỗng ban đầu
        cart = new Cart();
        cart.setItems(new ArrayList<>());

        // Sách mẫu
        book = new Book();
        book.setId(1L);
        book.setTitle(BOOK_TITLE);
        book.setStockQuantity(BOOK_STOCK);

        // Người dùng mẫu
        user = new User();
        user.setId(USER_ID);
        user.setUsername(USERNAME);
    }

    private CartItem findCartItemByBookId(Cart cart, Long bookId) {
        return cart.getItems()
                .stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new AssertionError("CartItem with bookId " + bookId + " not found"));
    }

    @Test
    void shouldThrowException_WhenUserIdIsNull() {
        Exception ex = assertThrows(IllegalStateException.class,
                () -> cartService.addToCart(null, book, 2));

        // Kiểm tra thông báo lỗi
        assertThat(ex.getMessage(), is("User must be logged in to add items to cart"));

        // Đảm bảo repository không bị gọi
        verifyNoInteractions(cartRepository);
    }

    @Test
    void shouldThrowException_WhenUserNotFound() {
        // Giả lập userRepository trả về null
        when(userRepository.findById(USER_ID)).thenReturn(null);

        Exception ex = assertThrows(IllegalStateException.class,
                () -> cartService.addToCart(USER_ID, book, 2));

        assertThat(ex.getMessage(), is("User with id " + USER_ID + " not found"));

        verifyNoInteractions(cartRepository);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -5})
    void shouldThrowException_WhenQuantityIsInvalid(int invalidQuantity) {
        when(userRepository.findById(USER_ID)).thenReturn(user);

        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> cartService.addToCart(USER_ID, book, invalidQuantity));

        assertThat(ex.getMessage(), is("Quantity must be greater than 0"));

        verifyNoInteractions(cartRepository);
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 3})
    void shouldAddItem_WhenUserExistsAndStockEnough(int quantitySelected) {
        when(userRepository.findById(USER_ID)).thenReturn(user);
        when(cartRepository.getCart(USER_ID)).thenReturn(cart);

        cartService.addToCart(USER_ID, book, quantitySelected);

        assertThat(cart.getItems(), hasSize(1));

        // Kiểm tra item đúng bookId và đúng quantity
        CartItem savedItem = findCartItemByBookId(cart, book.getId());
        assertThat(savedItem.getQuantity(), is(quantitySelected));

        // Đảm bảo cart được save vào repository
        verify(cartRepository).saveCart(cart);
        verify(cartRepository).saveCartItem(cart.getItems());
    }

    @ParameterizedTest
    @ValueSource(ints = {10, 20, 50})
    void shouldLimitQuantity_WhenRequestedExceedsStock(int quantitySelected) {
        when(userRepository.findById(USER_ID)).thenReturn(user);
        when(cartRepository.getCart(USER_ID)).thenReturn(cart);

        cartService.addToCart(USER_ID, book, quantitySelected);

        assertThat(cart.getItems(), hasSize(1));

        // Số lượng phải bị giới hạn bằng tồn kho
        CartItem savedItem = findCartItemByBookId(cart, book.getId());
        assertThat(savedItem.getQuantity(), is(BOOK_STOCK));

        verify(cartRepository).saveCart(cart);
        verify(cartRepository).saveCartItem(cart.getItems());
    }

    @ParameterizedTest
    @CsvSource({
            "3, 4, 5",   // tổng 7 > tồn kho 5, kết quả = 5
            "100, 10, 5",   // tổng 110 > 5, kết quả = 5
            "5, 1, 5"    // tổng 6 > 5, kết quả = 5
    })
    void shouldAccumulateQuantityUpToStockLimit_WhenAddingMultipleTimes(
            int firstAdd, int secondAdd, int expectedQuantity) {

        when(userRepository.findById(USER_ID)).thenReturn(user);
        when(cartRepository.getCart(USER_ID)).thenReturn(cart);

        // Act: thêm 2 lần
        cartService.addToCart(USER_ID, book, firstAdd);
        cartService.addToCart(USER_ID, book, secondAdd);

        assertThat(cart.getItems(), hasSize(1));

        // Assert: quantity cuối cùng phải đúng như mong đợi
        CartItem savedItem = findCartItemByBookId(cart, book.getId());
        assertThat(savedItem.getQuantity(), is(expectedQuantity));

        // Mỗi lần add đều save
        verify(cartRepository, times(2)).saveCart(cart);
        verify(cartRepository, times(2)).saveCartItem(cart.getItems());
    }
}
