// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
public class SecurityGroupDto {

    private String sgId;
    private String groupName;
    private Boolean active;
    private LocalDateTime createDate;
    private LocalDateTime modifiedDate;
    private List<String> deviceInfo = new ArrayList<>();
    private String credId;
}
