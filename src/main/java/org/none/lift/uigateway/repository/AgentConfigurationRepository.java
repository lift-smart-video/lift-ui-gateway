// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.repository;

import org.none.lift.uigateway.entity.AgentConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AgentConfigurationRepository extends JpaRepository<AgentConfiguration, String> {

    @Modifying
    @Query(value = "UPDATE agent_configuration SET agent_schedule= :agentSchedule, configuration_check_schedule= :configurationCheckSchedule, ssl_verification= :sslVerification, force_process= :forceProcess, has_schedule_updated= :hasScheduleUpdated, modified_date=now() WHERE mac_address= :macAddress", nativeQuery = true)
    int updateAgentConfiguration(String macAddress, String agentSchedule, String configurationCheckSchedule, boolean sslVerification, boolean forceProcess, boolean hasScheduleUpdated);
//    @Query(value = "select ", nativeQuery = true)
//    int updateAgentConfiguration(String macAddress, String agentSchedule, String configurationCheckSchedule, boolean sslVerification, boolean forceProcess, boolean hasScheduleUpdated);
}
