package com.test.secondbuy.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "user_account_verification_token")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserAccountVerificationToken {
    @Id
    private String token;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_account")
    private UserAccount userAccount;
    private boolean used;
    @Column(name = "expiration_date")
    private Instant expirationDate;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;
}
