package ru.chernjakov.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.chernjakov.entity.enums.OperationType;
import ru.chernjakov.service.FinanceOperationService;

import java.math.BigDecimal;

/**
 * Finance transactions API (rest-service default port 8220).
 * <ul>
 *   <li>{@code POST http://127.0.0.1:8220/finance/transactions}</li>
 *   <li>{@code GET http://127.0.0.1:8220/finance/transactions?appUserId=1}</li>
 * </ul>
 */
@RestController
@RequestMapping("/finance/transactions")
public class FinanceOperationController {
    private final FinanceOperationService financeOperationService;

    public FinanceOperationController(FinanceOperationService financeOperationService) {
        this.financeOperationService = financeOperationService;
    }

    @PostMapping
    public ResponseEntity<?> createTransaction(@RequestBody CreateTransactionRequest request) {
        if (request.getAppUserId() == null || request.getType() == null || request.getAmount() == null) {
            return ResponseEntity.badRequest().body("appUserId, type and amount are required");
        }

        var savedOperation = financeOperationService.createOperation(
                request.getAppUserId(),
                request.getType(),
                request.getAmount(),
                request.getCategory(),
                request.getDescription()
        );

        if (savedOperation == null) {
            return ResponseEntity.badRequest().body("User not found");
        }
        return ResponseEntity.ok(savedOperation);
    }

    @GetMapping
    public ResponseEntity<?> getTransactions(@RequestParam("appUserId") Long appUserId) {
        return ResponseEntity.ok(financeOperationService.getUserOperations(appUserId));
    }

    public static class CreateTransactionRequest {
        private Long appUserId;
        private OperationType type;
        private BigDecimal amount;
        private String category;
        private String description;

        public Long getAppUserId() {
            return appUserId;
        }

        public void setAppUserId(Long appUserId) {
            this.appUserId = appUserId;
        }

        public OperationType getType() {
            return type;
        }

        public void setType(OperationType type) {
            this.type = type;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
