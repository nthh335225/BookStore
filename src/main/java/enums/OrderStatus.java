package enums;

public enum OrderStatus {
    PENDING,    // Đơn hàng mới, chờ xử lý
    COMPLETED,  // Thanh toán thành công
    CANCELED,   // Đơn hàng bị hủy
    FAILED      // Thanh toán thất bại
}
