package com.bank.controller;

import com.bank.dto.AccountRegisterRequest;
import com.bank.dto.AccountRegisterResponse;
import com.bank.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller xử lý đăng ký mở tài khoản ngân hàng.
 * Cung cấp các RESTful APIs cho phân hệ tài khoản.
 *
 * Author: AI
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    /**
     * Constructor Injection để tự động tiêm AccountService vào Controller.
     *
     * @param accountService dịch vụ xử lý tài khoản
     */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * REST API Đăng ký mở tài khoản mới.
     *
     * @param request dữ liệu đăng ký nhận từ client (yêu cầu kiểm tra validation)
     * @return phản hồi chứa thông tin tài khoản vừa tạo kèm HTTP Status 201 Created
     */
    @PostMapping("/register")
    public ResponseEntity<AccountRegisterResponse> register(@Valid @RequestBody AccountRegisterRequest request) {
        // Gọi service xử lý nghiệp vụ đăng ký
        AccountRegisterResponse response = accountService.register(request);
        
        // Trả về kết quả cho client kèm mã trạng thái HTTP 201 Created
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
