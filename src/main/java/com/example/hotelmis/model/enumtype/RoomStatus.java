package com.example.hotelmis.model.enumtype;

/**
 * Trạng thái hiện tại của phòng trong hệ thống.
 */
public enum RoomStatus {
    // Phòng trống, sẵn sàng đón khách
    AVAILABLE,

    // Phòng đang có khách lưu trú
    OCCUPIED,

    // Phòng đang được dọn dẹp vệ sinh
    CLEANING,

    // Phòng đang bảo trì hoặc sửa chữa
    MAINTENANCE
}