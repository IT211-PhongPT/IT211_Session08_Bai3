package com.example.it211_session08_bai3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefundRequest {

    @NotBlank(message = "Mã giao dịch không được để trống")
    @Pattern(
        regexp = "^[A-Za-z0-9_]+$",
        message = "Mã giao dịch chỉ được chứa chữ cái, chữ số và dấu gạch dưới. Ký tự đặc biệt không được phép."
    )
    private String transactionCode;

    @Positive(message = "Số tiền hoàn phải lớn hơn 0")
    private Double amount;
}
