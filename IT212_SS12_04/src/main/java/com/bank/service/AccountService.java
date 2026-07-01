package com.bank.service;

import com.bank.dto.AccountRegisterRequest;
import com.bank.dto.AccountRegisterResponse;

/**
 * Service Interface định nghĩa các nghiệp vụ liên quan đến tài khoản ngân hàng.
 *
 * Author: AI
 */
public interface AccountService {

    /**
     * Thực hiện đăng ký mở tài khoản ngân hàng cơ bản cho khách hàng.
     *
     * @param request dữ liệu đăng ký chứa thông tin khách hàng
     * @return thông tin tài khoản vừa tạo
     */
    AccountRegisterResponse register(AccountRegisterRequest request);
}
