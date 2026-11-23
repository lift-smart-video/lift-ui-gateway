// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.AgentConfigurationDto;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.repository.AgentConfigurationRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import sensoraas_api.api.AgentConfiguration;

import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AgentConfigurationService {

    Logger logger = LoggerFactory.getLogger(AgentConfigurationService.class);

    private final AgentConfigurationRepository agentConfigurationRepository;

    private final ModelMapper modelMapper;
    private SensorAsAgentService sensorAsAgentService;

    public Object fetchAllAgentConfigurations() {
        return new ResponseObject(agentConfigurationRepository.findAll().stream()
                .map(agentConfiguration -> modelMapper.map(agentConfiguration, AgentConfigurationDto.class)).collect(Collectors.toList()), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }
    public boolean isAgentConfigurationExistsForMAC(String macAddress) {
        return agentConfigurationRepository.existsById(macAddress);
    }
}
