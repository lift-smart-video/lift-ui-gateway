// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import org.none.lift.uigateway.controllers.AgentController;
import org.none.lift.uigateway.dtos.AgentConfigurationDto;
import org.none.lift.uigateway.dtos.CredentialsDto;
import org.none.lift.uigateway.dtos.SecurityGroupDto;
import org.none.lift.uigateway.repository.AgentConfigurationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.thrift.TException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sensoraas_api.agent.SensoraasAgentHandler;
import sensoraas_api.api.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorAsAgentService {

    Logger logger = LoggerFactory.getLogger(AgentController.class);

    private final SensoraasAgentHandler sensoraasAgentHandler;
    private final AgentConfigurationRepository agentConfigurationRepository;

    public SensoraaSContext establishContext(String authority, String name, Roles role) {
        Party party = new Party();
        party.setName(name);
        party.setRole(role);

        AppOrgRoleContext appOrgRoleContext = new AppOrgRoleContext();
        appOrgRoleContext.setAuthority(authority);
        appOrgRoleContext.setAgent(party);
        try {
            SensoraaSContext sensoraaSContext = sensoraasAgentHandler.establishContext(appOrgRoleContext, null);
            return sensoraaSContext;
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }


    public void addCredentials(CredentialsDto credentialsDto, SensoraaSContext sensoraaSContext) {
        logger.info("Executing Add Credentials for {}", credentialsDto);
        try {
            Credentials credentials = new Credentials();
            credentials.userId = credentialsDto.getUserId();
            credentials.password = credentialsDto.getPassword();
            credentials.setActive(credentialsDto.getActive());
//            sensoraasAgentHandler.addCredentials(credentials, credentialsDto.getDeviceId(), sensoraaSContext);
        } catch (Exception e) {
            logger.error((ExceptionUtils.getStackTrace(e)));
            throw new RuntimeException(e);
        }
        logger.info("Executed Add Credentials for {}", credentialsDto);
    }

    public void addSecurityGroup(SecurityGroupDto securityGroupDto, SensoraaSContext sensoraaSContext) {
        logger.info("Executing Add SecurityGroup for {}", securityGroupDto);

        try {
            sensoraasAgentHandler.addSecurityGroup(securityGroupDto.getGroupName(), securityGroupDto.getDeviceInfo(), null, sensoraaSContext);
        } catch (Exception e) {
            logger.error((ExceptionUtils.getStackTrace(e)));
            throw new RuntimeException(e);
        }
        logger.info("Executed Add SecurityGroup for {}", securityGroupDto);
    }

    public void addAgentConfiguration(AgentConfigurationDto agentConfigurationDto, SensoraaSContext sensoraaSContext) {
        logger.info("Executing Add Agent Configuration for {}", agentConfigurationDto);

        try {

            AgentConfiguration agentConfiguration = new AgentConfiguration(agentConfigurationDto.getMacAddress(), agentConfigurationDto.getAgentId(), agentConfigurationDto.getAgentSchedule(), agentConfigurationDto.getConfigurationCheckSchedule(), agentConfigurationDto.getSslVerification(), agentConfigurationDto.getForceProcess(), agentConfigurationDto.getHasScheduleUpdated());
            sensoraasAgentHandler.addAgentConfiguration(agentConfiguration, sensoraaSContext);
        } catch (Exception e) {
            logger.error((ExceptionUtils.getStackTrace(e)));
            throw new RuntimeException(e);
        }
        logger.info("Executed Add Agent Configuration for {}", agentConfigurationDto);
    }

    @Transactional
    public void updateAgentConfiguration(AgentConfigurationDto agentConfigurationDto, SensoraaSContext sensoraaSContext) {
        logger.info("Executing Update Agent Configuration for {}", agentConfigurationDto);
        int count = 0;
        try {
             count = agentConfigurationRepository.updateAgentConfiguration(agentConfigurationDto.getMacAddress(), agentConfigurationDto.getAgentSchedule(), agentConfigurationDto.getConfigurationCheckSchedule(), agentConfigurationDto.getSslVerification(), agentConfigurationDto.getForceProcess(), agentConfigurationDto.getHasScheduleUpdated());

        } catch (Exception e) {
            logger.error((ExceptionUtils.getStackTrace(e)));
            throw new RuntimeException(e);
        }
        logger.info("Executed Update Agent Configuration for {} - count: {}", agentConfigurationDto, count);
    }

    public boolean hasCredentialsAvailableForDevice(String deviceId) {
        return  false;
    }
}
