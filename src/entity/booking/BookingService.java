package entity.booking;

import java.math.BigDecimal;

public class BookingService {
    private int bookingId;
    private int serviceId;
    private int quantity;
    private BigDecimal unitPrice; // Snapshot giá tại thời điểm đặt

    public BookingService() {
    }

    public BookingService(int bookingId, int serviceId, int quantity, BigDecimal unitPrice) {
        this.bookingId = bookingId;
        this.serviceId = serviceId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}