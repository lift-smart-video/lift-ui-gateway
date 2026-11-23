// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.enums;

import lombok.Getter;

@Getter
public enum AccessClass {
    ADMIN(0),
    USER(1);

    private final int value;

    private AccessClass(int value) {
        this.value = value;
    }

    public static AccessClass findByValue(int value) {
        switch (value) {
            case 0:
                return ADMIN;
            case 1:
                return USER;
            default:
                return null;
        }
    }
}
