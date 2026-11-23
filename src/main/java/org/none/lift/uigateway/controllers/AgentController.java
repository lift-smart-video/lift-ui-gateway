// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.AgentConfigurationDto;
import org.none.lift.uigateway.dtos.CredentialsDto;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.dtos.SecurityGroupDto;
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
@RequestMapping("/ui-gateway/agent")
public class AgentController {

    private final SensorAsAgentService sensorAsAgentService;
    private final AgentConfigurationService agentConfigurationService;

    Logger logger = LoggerFactory.getLogger(AgentController.class);

    @PostMapping(value = "addCredentials", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> addCredentials(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestBody CredentialsDto credentialsDto) {
        if (Objects.nonNull(sensoraaSContext)) {
//            if(sensorAsAgentService.hasCredentialsAvailableForDevice(credentialsDto.getDeviceId())){
//                return ResponseEntity.ok(new ResponseObject("Credentials already available for the device.", ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.RESPONSE_STATUS_FAILURE));
//            }
            sensorAsAgentService.addCredentials(credentialsDto, sensoraaSContext);
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

    @PostMapping(value = "addSecurityGroup", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> addSecurityGroupDetails(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestBody SecurityGroupDto securityGroupDto) {
        if (Objects.nonNull(sensoraaSContext)) {
            sensorAsAgentService.addSecurityGroup(securityGroupDto, sensoraaSContext);
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

    @PutMapping(value = "updateSecurityGroup/{sgId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> updateSecurityGroup(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @PathVariable("sgId") String securityGroupId, @RequestBody SecurityGroupDto securityGroupDto) {
        if (Objects.nonNull(securityGroupId) && Objects.nonNull(securityGroupDto)) {
            sensorAsAgentService.addSecurityGroup(securityGroupDto, sensoraaSContext);
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

    @PostMapping(value = "saveAgentConfiguration", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> saveAgentConfiguration(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestBody AgentConfigurationDto agentConfigurationDto) {
        if (Objects.nonNull(sensoraaSContext)) {
            if (agentConfigurationService.isAgentConfigurationExistsForMAC(agentConfigurationDto.getMacAddress())) {
                sensorAsAgentService.updateAgentConfiguration(agentConfigurationDto, sensoraaSContext);
            } else {
                sensorAsAgentService.addAgentConfiguration(agentConfigurationDto, sensoraaSContext);
            }
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

}
