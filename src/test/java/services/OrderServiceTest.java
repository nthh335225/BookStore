package services;

import enums.OrderStatus;
import models.Book;
import models.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import repositories.IBookRepository;
import repositories.IOrderRepository;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

public class OrderServiceTest {
    private IBookRepository bookRepository;
    private IOrderRepository orderRepository;
    private OrderService orderService;
    private Book book;
    private Order order;

    @BeforeEach
    void setUp() {
        bookRepository = mock(IBookRepository.class);
        orderRepository = mock(IOrderRepository.class);

        orderService = new OrderService(bookRepository, orderRepository);

        book = new Book();
        book.setId(1L);
        book.setTitle("Refactoring");
        book.setStockQuantity(10);

        order = new Order();
        order.setId(1L);
        order.setBookId(1L);
        order.setQuantity(4);

        when(bookRepository.getBook(1L)).thenReturn(book);
    }

    @ParameterizedTest
    @CsvSource({
            "10, 4, 6",   // stock 10, mua 4 -> còn 6
            "8, 2, 6",    // stock 8, mua 2 -> còn 6
            "6, 6, 0"     // stock 6, mua 6 -> còn 0
    })
    void shouldReduceStockAndCreateOrder_WhenCheckoutSuccessful(
            int initialStock, int orderQuantity, int expectedRemainingStock) {

        // Arrange
        book.setStockQuantity(initialStock);
        order.setQuantity(orderQuantity);
        when(bookRepository.getBook(order.bookId)).thenReturn(book);

        // Act
        Order result = orderService.checkout(order);

        // Assert tồn kho đã giảm đúng
        assertThat(book.stockQuantity, is(expectedRemainingStock));
        assertThat(result.getStatus(), is(OrderStatus.PENDING));

        // Verify book được update
        verify(bookRepository).getBook(order.bookId);
        verify(bookRepository).update(argThat(updatedBook ->
                updatedBook.getStockQuantity() == expectedRemainingStock
                        && updatedBook.getId().equals(book.getId())
        ));

        // Verify order được lưu đúng thông tin
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository, times(1)).create(orderCaptor.capture());

        Order savedOrder = orderCaptor.getValue();
        assertThat(savedOrder, allOf(
                hasProperty("bookId", is(order.bookId)),
                hasProperty("quantity", is(orderQuantity)),
                hasProperty("status", is(OrderStatus.PENDING))
        ));
    }


    @ParameterizedTest
    @ValueSource(ints = {11, 20, 100})
    void shouldThrowException_WhenCheckoutExceedsStock(int quantity) {
        order.setQuantity(quantity);

        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout(order));

        assertThat(ex.getMessage(), is("Stock exceeds maximum stock"));

        verify(bookRepository).getBook(1L);
        verify(bookRepository, never()).update(any());
        verify(orderRepository, never()).create(any());
    }

    @Test
    void shouldThrowException_WhenBookNotFound() {
        long bookId = 2L;
        when(bookRepository.getBook(bookId)).thenReturn(null);
        order.setBookId(bookId);

        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout(order));

        assertThat(ex.getMessage(), is("Book not found with id " +  bookId));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5, 1000})
    void shouldRestoreStockAndSetCanceled_WhenOrderCanceled(int stockQuantity) {
        // Giả sử đơn hàng đã được checkout trước đó
        orderService.checkout(order);

        book.setStockQuantity(stockQuantity);
        when(bookRepository.getBook(order.bookId)).thenReturn(book);

        // Act
        orderService.cancelOrder(order);

        // Assert: tồn kho được trả lại = stockQuantity + order.quantity
        assertThat(book.stockQuantity, is(stockQuantity + order.quantity));

        // Verify bookRepository.update được gọi khi checkout và khi cancel
        verify(bookRepository, times(2)).update(book);

        // Verify orderRepository.create được gọi khi checkout
        verify(orderRepository).create(order);

        // Verify orderRepository.update được gọi khi cancel với status = CANCELED
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).update(orderCaptor.capture());

        Order updatedOrder = orderCaptor.getValue();
        assertThat(updatedOrder, allOf(
                hasProperty("id", is(order.id)),
                hasProperty("bookId", is(order.bookId)),
                hasProperty("quantity", is(order.quantity)),
                hasProperty("status", is(OrderStatus.CANCELED))
        ));
    }

}
