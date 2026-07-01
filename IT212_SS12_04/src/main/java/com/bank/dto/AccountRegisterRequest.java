package com.bank.dto;

import com.bank.validation.ValidCitizenId;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO chứa thông tin yêu cầu đăng ký mở tài khoản ngân hàng.
 * Thực hiện kiểm tra tính hợp lệ của dữ liệu đầu vào.
 *
 * Author: AI
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountRegisterRequest {

    /**
     * Họ tên của khách hàng. Không được để trống.
     */
    @NotBlank(message = "Full name is required.")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters.")
    @Pattern(regexp = "^[a-zA-ZÀ-ỹ\\s]+$", message = "Full name must contain only letters and spaces.")
    private String fullName;

    /**
     * Số điện thoại liên hệ. Không được để trống và phải đúng định dạng số điện thoại Việt Nam.
     */
    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^(0|\\+84)[35789]\\d{8}$", message = "Phone number must be a valid Vietnamese phone number.")
    private String phone;

    /**
     * Địa chỉ Email. Không được để trống và phải đúng định dạng email.
     */
    @NotBlank(message = "Email is required.")
    @Email(message = "Email must be a valid email address.")
    private String email;

    /**
     * Số căn cước công dân. Không được để trống và phải đúng 12 chữ số.
     */
    @NotBlank(message = "Citizen ID is required.")
    @ValidCitizenId
    private String citizenId;
}
