package com.example.it211_session08_bai3.controller;

import com.example.it211_session08_bai3.dto.PaymentRequest;
import com.example.it211_session08_bai3.dto.RefundRequest;
import com.example.it211_session08_bai3.entity.Transaction;
import com.example.it211_session08_bai3.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/domestic")
    public ResponseEntity<Transaction> domestic(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(
                paymentService.processDomesticPayment(request.getAmount(), request.getCurrency())
        );
    }

    @PostMapping("/international")
    public ResponseEntity<Transaction> international(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(
                paymentService.processInternationalPayment(request.getAmount(), request.getCurrency())
        );
    }

    @PostMapping("/refund")
    public ResponseEntity<Transaction> refund(
            @Valid @RequestBody RefundRequest request) {
        return ResponseEntity.ok(
                paymentService.processRefund(request.getTransactionCode(), request.getAmount())
        );
    }
}
