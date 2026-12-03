package com.example.hotelmis.model.dto;

/**
 * DTO chứa thông tin phòng để thêm vào Đơn đặt phòng.
 */
public class BookingRoomInput {
    private Long roomId;
    private String expectedCheckIn;
    private String expectedCheckOut;

    // Khởi tạo đối tượng rỗng
    public BookingRoomInput() {}

    // Khởi tạo nhanh với đầy đủ thông tin phòng
    public BookingRoomInput(Long roomId, String expectedCheckIn, String expectedCheckOut) {
        this.roomId = roomId;
        this.expectedCheckIn = expectedCheckIn;
        this.expectedCheckOut = expectedCheckOut;
    }

    // Lấy ID phòng được chọn
    public Long getRoomId() { return roomId; }
    // Gán ID phòng được chọn
    public void setRoomId(Long roomId) { this.roomId = roomId; }

    // Lấy thời gian dự kiến nhận phòng
    public String getExpectedCheckIn() { return expectedCheckIn; }
    // Gán thời gian dự kiến nhận phòng
    public void setExpectedCheckIn(String expectedCheckIn) { this.expectedCheckIn = expectedCheckIn; }

    // Lấy thời gian dự kiến trả phòng
    public String getExpectedCheckOut() { return expectedCheckOut; }
    // Gán thời gian dự kiến trả phòng
    public void setExpectedCheckOut(String expectedCheckOut) { this.expectedCheckOut = expectedCheckOut; }
}