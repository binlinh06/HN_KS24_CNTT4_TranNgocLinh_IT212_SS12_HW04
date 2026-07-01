package com.bank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO chứa thông tin kết quả trả về sau khi đăng ký tài khoản thành công.
 *
 * Author: AI
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountRegisterResponse {

    /**
     * ID tự sinh của tài khoản vừa tạo.
     */
    private Long accountId;

    /**
     * Số tài khoản ngân hàng được cấp ngẫu nhiên.
     */
    private String accountNumber;

    /**
     * Trạng thái đăng ký tài khoản (PENDING).
     */
    private String status;
}
