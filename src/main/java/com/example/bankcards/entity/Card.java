package com.example.bankcards.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cards")
@Data
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull
    @Column(unique = true, nullable = false)
    @Size(min = 16, max = 16)
    private String cardNumber;

    @NotNull
    @Column(nullable = false)
    private String CardHolderName;

    @NotNull
    @Column(nullable = false)
    private LocalDate expirationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @NotNull
    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Transient
    private String maskedCardNumber;

    public enum Status {
        ACTIVE, BLOCKED, EXPIRED
    }

    @PostLoad
    private void maskCardNumber() {
        if (this.cardNumber != null && this.cardNumber.length() == 16) {
            this.maskedCardNumber = "**** **** **** " + this.cardNumber.substring(12);
        } else {
            this.maskedCardNumber = "**** **** **** ****";
        }
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(this.expirationDate);
    }

    @PrePersist
    @PreUpdate
    private void updateStatus() {
        if (isExpired() && this.status != Status.EXPIRED) {
            this.status = Status.EXPIRED;
        }
    }
}
