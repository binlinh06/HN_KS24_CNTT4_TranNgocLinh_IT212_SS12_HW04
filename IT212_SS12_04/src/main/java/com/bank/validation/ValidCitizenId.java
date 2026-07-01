package com.bank.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation kiểm tra tính hợp lệ của Số căn cước công dân (Citizen ID).
 * Số căn cước phải chứa đúng 12 chữ số.
 *
 * Author: AI
 */
@Documented
@Constraint(validatedBy = CitizenIdValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCitizenId {
    
    /**
     * Thông báo lỗi mặc định khi không hợp lệ.
     *
     * @return message thông báo lỗi
     */
    String message() default "Citizen ID must contain exactly 12 digits.";

    /**
     * Nhóm validation.
     *
     * @return các nhóm validation
     */
    Class<?>[] groups() default {};

    /**
     * Payload mang thông tin metadata bổ sung cho validator.
     *
     * @return các class payload
     */
    Class<? extends Payload>[] payload() default {};
}
