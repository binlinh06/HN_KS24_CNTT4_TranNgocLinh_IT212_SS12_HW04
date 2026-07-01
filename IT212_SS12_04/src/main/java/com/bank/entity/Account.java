package com.bank.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp Entity biểu diễn bảng accounts trong cơ sở dữ liệu.
 * Lưu trữ thông tin tài khoản ngân hàng của khách hàng.
 *
 * Author: AI
 */
@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    /**
     * Khóa chính tự sinh của tài khoản.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long accountId;

    /**
     * Số tài khoản ngẫu nhiên gồm 10-12 chữ số.
     */
    @Column(name = "account_number", unique = true, nullable = false, length = 12)
    private String accountNumber;

    /**
     * Họ tên khách hàng.
     */
    @Column(name = "full_name", nullable = false)
    private String fullName;

    /**
     * Số điện thoại liên hệ.
     */
    @Column(name = "phone", nullable = false, length = 15)
    private String phone;

    /**
     * Email khách hàng.
     */
    @Column(name = "email", nullable = false)
    private String email;

    /**
     * Số căn cước công dân.
     */
    @Column(name = "citizen_id", unique = true, nullable = false, length = 12)
    private String citizenId;

    /**
     * Trạng thái tài khoản (mặc định ban đầu là PENDING).
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    /**
     * Thời gian tạo tài khoản.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Tự động gán thời gian tạo trước khi lưu vào database.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
