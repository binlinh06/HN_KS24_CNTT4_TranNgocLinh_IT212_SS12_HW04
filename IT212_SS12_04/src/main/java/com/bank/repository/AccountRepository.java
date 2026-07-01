package com.bank.repository;

import com.bank.entity.Account;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository kết nối và thực hiện truy vấn bảng accounts trong cơ sở dữ liệu.
 *
 * Author: AI
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Tìm kiếm tài khoản thông qua Số căn cước công dân.
     *
     * @param citizenId Số căn cước công dân cần tìm
     * @return Optional chứa thông tin tài khoản nếu có
     */
    Optional<Account> findByCitizenId(String citizenId);

    /**
     * Kiểm tra xem số tài khoản đã tồn tại trong hệ thống hay chưa.
     *
     * @param accountNumber Số tài khoản cần kiểm tra
     * @return true nếu đã tồn tại, ngược lại false
     */
    boolean existsByAccountNumber(String accountNumber);

    /**
     * Kiểm tra xem email đã tồn tại trong hệ thống hay chưa.
     *
     * @param email Email cần kiểm tra
     * @return true nếu đã tồn tại, ngược lại false
     */
    boolean existsByEmail(String email);

    /**
     * Kiểm tra xem số điện thoại đã tồn tại trong hệ thống hay chưa.
     *
     * @param phone Số điện thoại cần kiểm tra
     * @return true nếu đã tồn tại, ngược lại false
     */
    boolean existsByPhone(String phone);
}
