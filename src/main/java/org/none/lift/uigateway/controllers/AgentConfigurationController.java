// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.AgentConfigurationDto;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.services.AgentConfigurationService;
import org.none.lift.uigateway.services.SensorAsAgentService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sensoraas_api.api.SensoraaSContext;

import java.util.Objects;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway")
public class AgentConfigurationController {

    Logger logger = LoggerFactory.getLogger(AgentConfigurationController.class);

    private final AgentConfigurationService agentConfigurationService;
    private final SensorAsAgentService sensorAsAgentService;

    @GetMapping("/fetchAllAgentConfigurations")
    public ResponseEntity<Object> fetchAllAgentConfigurations() {
        return ResponseEntity.ok(agentConfigurationService.fetchAllAgentConfigurations());
    }

}
