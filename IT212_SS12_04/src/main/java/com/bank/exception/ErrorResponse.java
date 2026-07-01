package com.bank.exception;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO định nghĩa cấu trúc JSON báo lỗi thống nhất trả về cho client.
 *
 * Author: AI
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    /**
     * Thời điểm xảy ra lỗi (dạng ISO-8601 String).
     */
    private String timestamp;

    /**
     * Mã trạng thái HTTP (ví dụ: 400, 500,...).
     */
    private int status;

    /**
     * Thông điệp tóm tắt lỗi.
     */
    private String message;

    /**
     * Danh sách chi tiết các lỗi cụ thể (ví dụ: lỗi validation từng trường).
     */
    private List<String> errors;
}
