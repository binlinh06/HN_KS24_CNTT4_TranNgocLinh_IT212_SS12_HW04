package com.bank.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Bộ xử lý ngoại lệ toàn cục cho ứng dụng.
 * Bắt các ngoại lệ phát sinh trong quá trình xử lý API và định dạng lại thành JSON lỗi thống nhất.
 *
 * Author: AI
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Xử lý lỗi Validate dữ liệu đầu vào của Request Body (@Valid).
     *
     * @param ex ngoại lệ MethodArgumentNotValidException phát sinh
     * @return phản hồi chứa cấu trúc JSON lỗi chuẩn với HTTP Status 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        // Lấy tất cả các thông báo lỗi của từng trường dữ liệu không hợp lệ
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now().format(TIMESTAMP_FORMATTER))
                .status(HttpStatus.BAD_REQUEST.value())
                .message("Validation failed")
                .errors(errors)
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý lỗi vi phạm các ràng buộc dữ liệu trực tiếp trên tham số hoặc thực thể (ConstraintViolation).
     *
     * @param ex ngoại lệ ConstraintViolationException phát sinh
     * @return phản hồi chứa cấu trúc JSON lỗi chuẩn với HTTP Status 400
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException ex) {
        // Thu thập tất cả các thông điệp vi phạm ràng buộc
        List<String> errors = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toList());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now().format(TIMESTAMP_FORMATTER))
                .status(HttpStatus.BAD_REQUEST.value())
                .message("Constraint violation")
                .errors(errors)
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý các ngoại lệ về tham số không hợp lệ hoặc logic nghiệp vụ (như trùng Citizen ID).
     *
     * @param ex ngoại lệ IllegalArgumentException phát sinh
     * @return phản hồi chứa cấu trúc JSON lỗi chuẩn với HTTP Status 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now().format(TIMESTAMP_FORMATTER))
                .status(HttpStatus.BAD_REQUEST.value())
                .message("Invalid business request")
                .errors(List.of(ex.getMessage()))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý tất cả các ngoại lệ chưa được khai báo xử lý cụ thể (lỗi máy chủ nội bộ).
     *
     * @param ex ngoại lệ Exception phát sinh
     * @return phản hồi chứa cấu trúc JSON lỗi chuẩn với HTTP Status 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now().format(TIMESTAMP_FORMATTER))
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Internal server error")
                .errors(List.of(ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred."))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
