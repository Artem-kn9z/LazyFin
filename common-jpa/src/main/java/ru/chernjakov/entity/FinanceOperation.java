package ru.chernjakov.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import ru.chernjakov.entity.enums.OperationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "finance_operation")
public class FinanceOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private AppUser appUser;

    @Enumerated(EnumType.STRING)
    private OperationType type;

    @Column(nullable = false)
    private BigDecimal amount;

    private String category;

    private String description;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
