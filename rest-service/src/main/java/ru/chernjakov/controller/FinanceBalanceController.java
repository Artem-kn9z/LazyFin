package ru.chernjakov.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.chernjakov.service.FinanceOperationService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/finance")
public class FinanceBalanceController {
    private final FinanceOperationService financeOperationService;

    public FinanceBalanceController(FinanceOperationService financeOperationService) {
        this.financeOperationService = financeOperationService;
    }

    /**
     * Full URL example: {@code http://127.0.0.1:8220/finance/balance?appUserId=1}
     */
    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(@RequestParam("appUserId") Long appUserId) {
        BigDecimal balance = financeOperationService.getBalance(appUserId);
        return ResponseEntity.ok(new BalanceResponse(appUserId, balance));
    }

    public static class BalanceResponse {
        private final Long appUserId;
        private final BigDecimal balance;

        public BalanceResponse(Long appUserId, BigDecimal balance) {
            this.appUserId = appUserId;
            this.balance = balance;
        }

        public Long getAppUserId() {
            return appUserId;
        }

        public BigDecimal getBalance() {
            return balance;
        }
    }
}
