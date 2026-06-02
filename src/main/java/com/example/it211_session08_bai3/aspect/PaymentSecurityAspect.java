package com.example.it211_session08_bai3.aspect;

import com.example.it211_session08_bai3.annotation.*;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@Aspect
@Component
public class PaymentSecurityAspect {

    @Value("${payment.otp.default}")
    private String validOtp;

    @Before("@annotation(requireOtp)")
    public void verifyOtp(JoinPoint joinPoint, RequireOtp requireOtp) {
        String methodName = joinPoint.getSignature().getName();
        log.info("OTP Verification Aspect: kiểm tra OTP cho method={}", methodName);

        HttpServletRequest request = getCurrentRequest();
        String otpHeader = request.getHeader("X-OTP");

        if (otpHeader == null || otpHeader.isBlank()) {
            log.warn("OTP bị thiếu trong Header cho method={}", methodName);
            throw new SecurityException(
                    "Yêu cầu bị từ chối: Header X-OTP không được để trống.");
        }

        if (!validOtp.equals(otpHeader.trim())) {
            log.warn("OTP không hợp lệ cho method={}: nhận được '{}'", methodName, otpHeader);
            throw new SecurityException(
                    "Yêu cầu bị từ chối: OTP không chính xác. Giao dịch quốc tế bị hủy.");
        }

        log.info("OTP hợp lệ — cho phép thực thi method={}", methodName);
    }

    @Before("@annotation(requireManagerApproval)")
    public void verifyManagerRole(JoinPoint joinPoint, RequireManagerApproval requireManagerApproval) {
        String methodName = joinPoint.getSignature().getName();
        log.info("Manager Approval Aspect: kiểm tra role cho method={}", methodName);

        HttpServletRequest request = getCurrentRequest();
        String roleHeader = request.getHeader("X-Role");

        if (roleHeader == null || roleHeader.isBlank()) {
            log.warn("Header X-Role bị thiếu cho method={}", methodName);
            throw new SecurityException(
                    "Yêu cầu bị từ chối: Header X-Role không được để trống.");
        }

        if (!"MANAGER".equalsIgnoreCase(roleHeader.trim())) {
            log.warn("Không đủ quyền cho method={}: role nhận được='{}'", methodName, roleHeader);
            throw new SecurityException(
                    "Yêu cầu bị từ chối: chỉ MANAGER mới được thực hiện hoàn tiền. " +
                    "Role hiện tại: '" + roleHeader + "'");
        }

        log.info("Manager role hợp lệ — cho phép thực thi method={}", methodName);
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            throw new IllegalStateException(
                    "Aspect không thể lấy HttpServletRequest: không có request context hiện tại.");
        }
        return attributes.getRequest();
    }
}
