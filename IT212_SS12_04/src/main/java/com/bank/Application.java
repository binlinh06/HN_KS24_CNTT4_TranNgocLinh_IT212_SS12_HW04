package com.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi chạy ứng dụng Spring Boot.
 *
 * Author: AI
 */
@SpringBootApplication
public class Application {

    /**
     * Phương thức main khởi tạo ngữ cảnh và chạy ứng dụng Spring.
     *
     * @param args tham số dòng lệnh truyền vào nếu có
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
