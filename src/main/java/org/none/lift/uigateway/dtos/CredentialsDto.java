// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import org.none.lift.uigateway.enums.AccessClass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class CredentialsDto {
    private String credId;
    private String userId;
    private String password;
    private Boolean active;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
    private AccessClass accessClass;

    public CredentialsDto(String credId, String userId, String password, int accessClass) {
        this.credId = credId;
        this.userId = userId;
        this.password = password;
        this.accessClass = AccessClass.findByValue(accessClass);
    }

    public CredentialsDto(String credId, String userId, String password, int accessClass, Timestamp createDate, Timestamp modifiedDate, Boolean active) {
        this.credId = credId;
        this.userId = userId;
        this.password = password;
        this.accessClass = AccessClass.findByValue(accessClass);
        this.createdDate = createDate.toLocalDateTime();
        this.modifiedDate = modifiedDate.toLocalDateTime();
        this.active = active;
    }
}
