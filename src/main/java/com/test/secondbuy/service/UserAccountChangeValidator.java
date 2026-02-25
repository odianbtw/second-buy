package com.test.secondbuy.service;


import com.test.secondbuy.entity.UserAccount;

public interface UserAccountChangeValidator {
    void validate(UserAccount current, UserAccount updated);
}
