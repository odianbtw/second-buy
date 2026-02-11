package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;
import org.springframework.stereotype.Service;


@Service
public class StabVerificationService implements VerificationService{
    @Override
    public void createUserAccountVerificationToken(UserAccount userAccount) {
        System.out.println("Created verification token");
    }
}
