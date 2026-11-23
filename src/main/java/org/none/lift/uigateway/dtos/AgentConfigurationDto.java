// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class AgentConfigurationDto {

    private String macAddress;

    private String agentId;

    private String agentSchedule;

    private String configurationCheckSchedule;

    private Boolean sslVerification;

    private Boolean forceProcess;

    private Boolean hasScheduleUpdated;

    private LocalDateTime createdDate;

    private LocalDateTime modifiedDate;

}
