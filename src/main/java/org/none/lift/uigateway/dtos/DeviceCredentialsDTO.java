// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class DeviceCredentialsDTO {
    private String deviceId;
    private String securityGroupName;
    private String sgId;
    private List<CredentialsDto> credentialsDtos;
    private List<String> deviceInfoList;
}
