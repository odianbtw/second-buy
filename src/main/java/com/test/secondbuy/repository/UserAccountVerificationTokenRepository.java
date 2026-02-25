package com.test.secondbuy.repository;

import com.test.secondbuy.entity.UserAccountVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface UserAccountVerificationTokenRepository extends JpaRepository<UserAccountVerificationToken, String> {
    @Query("""
    from UserAccountVerificationToken u 
    left join fetch u.userAccount 
    where u.token = :token 
    and u.used = false 
    and u.expirationDate > :now
    """)
    Optional<UserAccountVerificationToken> findValidToken(@Param("token") String token, @Param("now") Instant currentTime);
}

