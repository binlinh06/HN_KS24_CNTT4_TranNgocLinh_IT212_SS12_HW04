package com.bank.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator thực hiện kiểm tra tính hợp lệ của Số căn cước công dân (Citizen ID).
 * Yêu cầu: đúng 12 chữ số, chỉ chứa các ký tự số.
 *
 * Author: AI
 */
public class CitizenIdValidator implements ConstraintValidator<ValidCitizenId, String> {

    @Override
    public void initialize(ValidCitizenId constraintAnnotation) {
        // Khởi tạo validator (nếu cần thiết)
    }

    /**
     * Kiểm tra tính hợp lệ của citizenId.
     *
     * @param citizenId dữ liệu cần validate
     * @param context ngữ cảnh validation
     * @return true nếu dữ liệu hợp lệ, ngược lại false
     */
    @Override
    public boolean isValid(String citizenId, ConstraintValidatorContext context) {
        // Nếu citizenId là null, ta bỏ qua không báo lỗi ở validator này
        // để annotation @NotBlank đảm nhận thông báo lỗi chính xác.
        if (citizenId == null) {
            return true;
        }

        // Kiểm tra bằng Regular Expression: chỉ chứa số và có độ dài đúng 12 chữ số.
        return citizenId.matches("^\\d{12}$");
    }
}
