package com.bank.service;

import com.bank.dto.AccountRegisterRequest;
import com.bank.dto.AccountRegisterResponse;
import com.bank.entity.Account;
import com.bank.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit Test cho lớp AccountServiceImpl sử dụng JUnit 5 và Mockito.
 *
 * Author: Senior QA & Test Automation Engineer
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private AccountRegisterRequest validRequest;
    private Account savedAccount;

    @BeforeEach
    void setUp() {
        validRequest = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        savedAccount = Account.builder()
                .accountId(1L)
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .accountNumber("1234567890")
                .status("PENDING")
                .build();
    }

    @Test
    @DisplayName("Đăng ký thành công - các trường hợp dữ liệu hợp lệ và duy nhất")
    void register_Success() {
        // Arrange
        when(accountRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(accountRepository.existsByPhone(validRequest.getPhone())).thenReturn(false);
        when(accountRepository.findByCitizenId(validRequest.getCitizenId())).thenReturn(Optional.empty());
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // Act
        AccountRegisterResponse response = accountService.register(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertEquals("1234567890", response.getAccountNumber());
        assertEquals("PENDING", response.getStatus());

        // Verify Repository được gọi đúng
        verify(accountRepository, times(1)).existsByEmail(validRequest.getEmail());
        verify(accountRepository, times(1)).existsByPhone(validRequest.getPhone());
        verify(accountRepository, times(1)).findByCitizenId(validRequest.getCitizenId());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Email đã tồn tại trong hệ thống")
    void register_EmailAlreadyExists_ThrowsException() {
        // Arrange
        when(accountRepository.existsByEmail(validRequest.getEmail())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.register(validRequest);
        });

        assertEquals("Email is already registered in the system.", exception.getMessage());

        // Verify Repository được gọi đúng và các bước tiếp theo không chạy
        verify(accountRepository, times(1)).existsByEmail(validRequest.getEmail());
        verify(accountRepository, never()).existsByPhone(anyString());
        verify(accountRepository, never()).findByCitizenId(anyString());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Số điện thoại đã tồn tại trong hệ thống")
    void register_PhoneAlreadyExists_ThrowsException() {
        // Arrange
        when(accountRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(accountRepository.existsByPhone(validRequest.getPhone())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.register(validRequest);
        });

        assertEquals("Phone number is already registered in the system.", exception.getMessage());

        // Verify Repository được gọi đúng và các bước tiếp theo không chạy
        verify(accountRepository, times(1)).existsByEmail(validRequest.getEmail());
        verify(accountRepository, times(1)).existsByPhone(validRequest.getPhone());
        verify(accountRepository, never()).findByCitizenId(anyString());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Số CCCD đã tồn tại trong hệ thống")
    void register_CitizenIdAlreadyExists_ThrowsException() {
        // Arrange
        when(accountRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(accountRepository.existsByPhone(validRequest.getPhone())).thenReturn(false);
        when(accountRepository.findByCitizenId(validRequest.getCitizenId())).thenReturn(Optional.of(savedAccount));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.register(validRequest);
        });

        assertEquals("Citizen ID is already registered in the system.", exception.getMessage());

        // Verify Repository được gọi đúng và không lưu
        verify(accountRepository, times(1)).existsByEmail(validRequest.getEmail());
        verify(accountRepository, times(1)).existsByPhone(validRequest.getPhone());
        verify(accountRepository, times(1)).findByCitizenId(validRequest.getCitizenId());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Xác nhận thông tin mapping từ Request DTO sang Entity được thực hiện chính xác")
    void register_VerifyDataMappingAndSave() {
        // Arrange
        when(accountRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(accountRepository.existsByPhone(validRequest.getPhone())).thenReturn(false);
        when(accountRepository.findByCitizenId(validRequest.getCitizenId())).thenReturn(Optional.empty());
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // Act
        accountService.register(validRequest);

        // Assert - Sử dụng ArgumentCaptor để bắt entity được truyền vào repository.save()
        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(accountCaptor.capture());

        Account capturedAccount = accountCaptor.getValue();
        assertNotNull(capturedAccount);
        assertEquals(validRequest.getFullName(), capturedAccount.getFullName());
        assertEquals(validRequest.getEmail(), capturedAccount.getEmail());
        assertEquals(validRequest.getPhone(), capturedAccount.getPhone());
        assertEquals(validRequest.getCitizenId(), capturedAccount.getCitizenId());
        assertEquals("PENDING", capturedAccount.getStatus());
        assertNotNull(capturedAccount.getAccountNumber());
        assertTrue(capturedAccount.getAccountNumber().length() >= 10 && capturedAccount.getAccountNumber().length() <= 12);
    }
}
