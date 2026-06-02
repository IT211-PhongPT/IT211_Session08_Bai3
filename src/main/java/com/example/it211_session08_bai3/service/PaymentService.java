package com.example.it211_session08_bai3.service;

import com.example.it211_session08_bai3.annotation.RequireManagerApproval;
import com.example.it211_session08_bai3.annotation.RequireOtp;
import com.example.it211_session08_bai3.entity.Transaction;
import com.example.it211_session08_bai3.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    private final TransactionRepository transactionRepository;

    @Transactional
    public Transaction processDomesticPayment(Double amount, String currency) {
        Transaction txn = buildTransaction(amount, currency, "DOMESTIC");
        Transaction saved = transactionRepository.save(txn);
        log.info("Thanh toán nội địa thành công: code={}, amount={} {}",
                saved.getTransactionCode(), amount, currency);
        return saved;
    }

    @RequireOtp
    @Transactional
    public Transaction processInternationalPayment(Double amount, String currency) {
        Transaction txn = buildTransaction(amount, currency, "INTERNATIONAL");
        Transaction saved = transactionRepository.save(txn);
        log.info("Thanh toán quốc tế thành công: code={}, amount={} {}",
                saved.getTransactionCode(), amount, currency);
        return saved;
    }

    @RequireManagerApproval
    @Transactional
    public Transaction processRefund(String transactionCode, Double amount) {
        Transaction txn = buildTransaction(amount, "REFUND_CURRENCY", "REFUND");
        txn.setTransactionCode("RFD_" + transactionCode);
        Transaction saved = transactionRepository.save(txn);
        log.info("Hoàn tiền thành công: refundCode={}, originalTxn={}, amount={}",
                saved.getTransactionCode(), transactionCode, amount);
        return saved;
    }

    private Transaction buildTransaction(Double amount, String currency, String type) {
        Transaction txn = new Transaction();
        txn.setTransactionCode(type.substring(0, 3) + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        txn.setAmount(amount);
        txn.setCurrency(currency);
        txn.setType(type);
        return txn;
    }
}
