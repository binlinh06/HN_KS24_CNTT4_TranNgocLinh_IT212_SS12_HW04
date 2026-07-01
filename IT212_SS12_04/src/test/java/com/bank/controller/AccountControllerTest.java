package com.bank.controller;

import com.bank.dto.AccountRegisterRequest;
import com.bank.dto.AccountRegisterResponse;
import com.bank.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit Test cho lớp AccountController sử dụng MockMvc, JUnit 5 và Mockito.
 *
 * Author: Senior QA & Test Automation Engineer
 */
@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountService accountService;

    @Test
    @DisplayName("Đăng ký thành công - trả về mã 201 Created và thông tin tài khoản")
    void register_Success_Returns201Created() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        AccountRegisterResponse response = AccountRegisterResponse.builder()
                .accountId(1L)
                .accountNumber("1234567890")
                .status("PENDING")
                .build();

        when(accountService.register(any(AccountRegisterRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value(1))
                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        // Verify Service được gọi đúng
        verify(accountService, times(1)).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Email đã tồn tại - trả về mã 400 Bad Request")
    void register_EmailAlreadyExists_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        when(accountService.register(any(AccountRegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Email is already registered in the system."));

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid business request"))
                .andExpect(jsonPath("$.errors", hasItem("Email is already registered in the system.")));

        verify(accountService, times(1)).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Số điện thoại đã tồn tại - trả về mã 400 Bad Request")
    void register_PhoneAlreadyExists_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        when(accountService.register(any(AccountRegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Phone number is already registered in the system."));

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid business request"))
                .andExpect(jsonPath("$.errors", hasItem("Phone number is already registered in the system.")));

        verify(accountService, times(1)).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Số CCCD đã tồn tại - trả về mã 400 Bad Request")
    void register_CitizenIdAlreadyExists_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        when(accountService.register(any(AccountRegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Citizen ID is already registered in the system."));

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid business request"))
                .andExpect(jsonPath("$.errors", hasItem("Citizen ID is already registered in the system.")));

        verify(accountService, times(1)).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Validate thất bại - Thiếu Họ và tên (fullName trống)")
    void register_BlankFullName_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("") // trống
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem("Full name is required.")));

        verify(accountService, never()).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Validate thất bại - Họ và tên chứa ký tự không hợp lệ (số)")
    void register_InvalidFullNamePattern_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A123") // chứa số
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem("Full name must contain only letters and spaces.")));

        verify(accountService, never()).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Validate thất bại - Họ và tên độ dài dưới biên giới (1 ký tự)")
    void register_FullNameTooShort_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("A") // 1 ký tự
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem("Full name must be between 2 and 100 characters.")));

        verify(accountService, never()).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Validate thất bại - Họ và tên độ dài vượt biên giới (101 ký tự)")
    void register_FullNameTooLong_Returns400BadRequest() throws Exception {
        // Arrange
        String longName = "A".repeat(101);
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName(longName) // 101 ký tự
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem("Full name must be between 2 and 100 characters.")));

        verify(accountService, never()).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Validate thất bại - Sai định dạng Email")
    void register_InvalidEmail_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena.com") // sai định dạng email (thiếu @)
                .phone("0987654321")
                .citizenId("037098001234")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem("Email must be a valid email address.")));

        verify(accountService, never()).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Validate thất bại - Sai định dạng Số điện thoại")
    void register_InvalidPhone_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0123456789") // đầu số di động VN không bắt đầu bằng 01 (ở các đầu số mới 03/05/07/08/09)
                .citizenId("037098001234")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem("Phone number must be a valid Vietnamese phone number.")));

        verify(accountService, never()).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Validate thất bại - Thiếu Số CCCD (citizenId trống)")
    void register_BlankCitizenId_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("") // trống
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem("Citizen ID is required.")));

        verify(accountService, never()).register(any(AccountRegisterRequest.class));
    }

    @Test
    @DisplayName("Validate thất bại - Số CCCD không đủ 12 chữ số")
    void register_InvalidCitizenIdLength_Returns400BadRequest() throws Exception {
        // Arrange
        AccountRegisterRequest request = AccountRegisterRequest.builder()
                .fullName("Nguyễn Văn A")
                .email("nguyena@gmail.com")
                .phone("0987654321")
                .citizenId("0370980012") // 10 chữ số
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors", hasItem("Citizen ID must contain exactly 12 digits.")));

        verify(accountService, never()).register(any(AccountRegisterRequest.class));
    }
}
