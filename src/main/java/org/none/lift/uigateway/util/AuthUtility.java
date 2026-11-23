// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.util;

import lombok.AllArgsConstructor;
import org.jasypt.util.password.StrongPasswordEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class AuthUtility {

    private final StrongPasswordEncryptor strongPasswordEncryptor;

    public String getEncryptedPassword(String password) {
        String encryptPassword = strongPasswordEncryptor.encryptPassword(password);
        return encryptPassword;
    }

    public boolean authenticate(String rawPassword, String hashPassword) {
        if (strongPasswordEncryptor.checkPassword(rawPassword, hashPassword)) {
            return true;
        } else {
            return false;
        }
    }
}
