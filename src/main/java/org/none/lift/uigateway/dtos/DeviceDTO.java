// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import sensoraas_api.api.DeviceInfo;

@Getter
@Setter
@ToString
public class DeviceDTO extends DeviceInfo {
    private String networkId;
}
