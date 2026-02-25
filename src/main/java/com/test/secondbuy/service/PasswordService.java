package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;

public interface PasswordService {
    void changePassword(UserAccount user, String currentPassword, String newPassword);
}
