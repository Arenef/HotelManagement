package com.example.hotelmis.model.enumtype;

/**
 * Các phương thức thanh toán được hỗ trợ.
 */
public enum PaymentMethod {
    // Thanh toán bằng tiền mặt trực tiếp
    CASH,

    // Thanh toán qua thẻ tín dụng hoặc thẻ ATM
    CREDIT_CARD,

    // Thanh toán bằng hình thức chuyển khoản ngân hàng
    TRANSFER
}