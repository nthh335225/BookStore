package services;

import enums.OrderStatus;
import models.Book;
import models.Order;
import repositories.IBookRepository;
import repositories.IOrderRepository;

public class OrderService {
    private final IBookRepository bookRepository;
    private final IOrderRepository orderRepository;

    public OrderService(IBookRepository bookRepository, IOrderRepository orderRepository) {
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
    }

    // Thanh toán thành công: trừ tồn kho
    public Order checkout(Order order) {
        Book book = bookRepository.getBook(order.bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found with id " + order.bookId);
        }

        if (order.quantity > book.stockQuantity) {
            throw new IllegalArgumentException("Stock exceeds maximum stock");
        }

        // Trừ tồn kho
        book.setStockQuantity(book.stockQuantity - order.quantity);
        bookRepository.update(book);

        // Tạo đơn hàng
        order.setStatus(OrderStatus.PENDING); // hoặc COMPLETED tùy theo nghiệp vụ
        orderRepository.create(order);

        return order;
    }

    // Hủy đơn hàng: trả lại tồn kho
    public void cancelOrder(Order order) {
        Book book = bookRepository.getBook(order.bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found with id " + order.bookId);
        }

        book.setStockQuantity(book.stockQuantity + order.quantity);
        bookRepository.update(book);

        order.setStatus(OrderStatus.CANCELED);
        orderRepository.update(order);
    }
}
