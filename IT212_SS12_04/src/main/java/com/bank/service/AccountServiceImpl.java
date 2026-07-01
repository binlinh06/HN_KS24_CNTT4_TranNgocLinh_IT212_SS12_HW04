package com.bank.service;

import com.bank.dto.AccountRegisterRequest;
import com.bank.dto.AccountRegisterResponse;
import com.bank.entity.Account;
import com.bank.repository.AccountRepository;
import java.util.Random;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lớp cài đặt cụ thể cho dịch vụ quản lý và đăng ký tài khoản ngân hàng.
 * Thực hiện nghiệp vụ kiểm tra trùng lặp, sinh số tài khoản ngẫu nhiên, lưu thông tin.
 *
 * Author: AI
 */
@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final Random random = new Random();

    /**
     * Constructor Injection để tự động tiêm AccountRepository.
     *
     * @param accountRepository repository thao tác database
     */
    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * Thực hiện nghiệp vụ đăng ký tài khoản ngân hàng.
     *
     * @param request dữ liệu đăng ký chứa thông tin khách hàng
     * @return thông tin tài khoản vừa tạo
     */
    @Override
    @Transactional
    public AccountRegisterResponse register(AccountRegisterRequest request) {
        // 1. Kiểm tra trùng lặp Email
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered in the system.");
        }

        // 2. Kiểm tra trùng lặp Phone
        if (accountRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Phone number is already registered in the system.");
        }

        // 3. Kiểm tra trùng lặp Citizen ID (Căn cước công dân)
        // Nếu đã tồn tại tài khoản gắn với số CCCD này, ném lỗi nghiệp vụ.
        if (accountRepository.findByCitizenId(request.getCitizenId()).isPresent()) {
            throw new IllegalArgumentException("Citizen ID is already registered in the system.");
        }

        // 2. Sinh số tài khoản ngẫu nhiên từ 10 - 12 chữ số
        // Đảm bảo số tài khoản sinh ra là duy nhất bằng cách kiểm tra lại trong database.
        String accountNumber;
        do {
            accountNumber = generateRandomAccountNumber();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        // 3. Mapping dữ liệu từ Request DTO sang Entity Account
        Account account = Account.builder()
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .citizenId(request.getCitizenId())
                .accountNumber(accountNumber)
                .status("PENDING") // Gán trạng thái mặc định ban đầu là PENDING
                .build();

        // 4. Lưu thông tin tài khoản mới xuống cơ sở dữ liệu
        Account savedAccount = accountRepository.save(account);

        // 5. Mapping thông tin từ Entity đã lưu sang Response DTO trả về cho client
        return AccountRegisterResponse.builder()
                .accountId(savedAccount.getAccountId())
                .accountNumber(savedAccount.getAccountNumber())
                .status(savedAccount.getStatus())
                .build();
    }

    /**
     * Phương thức bổ trợ sinh số tài khoản ngẫu nhiên có độ dài từ 10 đến 12 chữ số.
     * Đảm bảo chữ số đầu tiên khác 0 để định dạng số trực quan hơn.
     *
     * @return chuỗi số tài khoản ngẫu nhiên
     */
    private String generateRandomAccountNumber() {
        // Sinh độ dài ngẫu nhiên từ 10 đến 12
        int length = 10 + random.nextInt(3); // Trả về 10, 11 hoặc 12
        
        StringBuilder sb = new StringBuilder();
        // Chữ số đầu tiên: Ngẫu nhiên từ 1-9 (tránh bắt đầu bằng số 0)
        sb.append(random.nextInt(9) + 1);
        
        // Các chữ số tiếp theo: Ngẫu nhiên từ 0-9
        for (int i = 1; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        
        return sb.toString();
    }
}
