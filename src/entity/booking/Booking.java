package entity.booking;

import entity.enums.BookingStatus;
import entity.enums.PreparationStatus;
import java.time.LocalDateTime;

public class Booking {
    private int bookingId;
    private int userId;
    private int roomId;
    private Integer supportStaffId; // Integer cho phép nhận giá trị null từ database
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int expectedParticipants;
    private BookingStatus status;
    private PreparationStatus preparationStatus;
    private String supportStaffName; // Tên nhân viên hỗ trợ (lấy từ JOIN)
    private LocalDateTime createdAt;

    public Booking() {
    }

    public Booking(int bookingId, int userId, int roomId, Integer supportStaffId, LocalDateTime startTime,
                   LocalDateTime endTime, int expectedParticipants, BookingStatus status,
                   PreparationStatus preparationStatus, LocalDateTime createdAt) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.roomId = roomId;
        this.supportStaffId = supportStaffId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.expectedParticipants = expectedParticipants;
        this.status = status;
        this.preparationStatus = preparationStatus;
        this.createdAt = createdAt;
    }

    // Getters
    public int getBookingId() { return bookingId; }
    public int getUserId() { return userId; }
    public int getRoomId() { return roomId; }
    public Integer getSupportStaffId() { return supportStaffId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public int getExpectedParticipants() { return expectedParticipants; }
    public BookingStatus getStatus() { return status; }
    public PreparationStatus getPreparationStatus() { return preparationStatus; }
    public String getSupportStaffName() { return supportStaffName; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public void setSupportStaffId(Integer supportStaffId) { this.supportStaffId = supportStaffId; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public void setExpectedParticipants(int expectedParticipants) { this.expectedParticipants = expectedParticipants; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public void setPreparationStatus(PreparationStatus preparationStatus) { this.preparationStatus = preparationStatus; }
    public void setSupportStaffName(String supportStaffName) { this.supportStaffName = supportStaffName; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("Booking [ID: %d | RoomID: %d | Time: %s to %s | Status: %s]",
                bookingId, roomId, startTime, endTime, status);
    }
}