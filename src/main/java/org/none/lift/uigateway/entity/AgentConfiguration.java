// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@NoArgsConstructor
@ToString
@Getter
@Setter
@Entity
@Table
public class AgentConfiguration {

    private static final long serialVersionUID = -3540907618792859981L;

    @Id
    private String macAddress;

    @Column
    private String agentId;

    @Column
    private String agentSchedule;

    @Column
    private String configurationCheckSchedule;

    @Column
    private Boolean sslVerification;

    @Column
    private Boolean forceProcess;

    @Column
    private Boolean hasScheduleUpdated;

    @Column
    private String blacklistedIps;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime createdDate;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime modifiedDate;

}
