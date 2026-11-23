// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.dtos.UserDetailsDto;
import org.none.lift.uigateway.services.SensorAsAPIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sensoraas_api.api.DeviceNetwork;
import sensoraas_api.api.SensoraaSContext;

import java.util.Objects;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway")
public class NetworkController {

    private final SensorAsAPIService sensorAsAPIService;

    @GetMapping("/networkList")
    public ResponseEntity<Object> getNetworkList(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext) {
        if (Objects.nonNull(sensoraaSContext)) {
            return ResponseEntity.ok(new ResponseObject(sensorAsAPIService.getDeviceNetworks(sensoraaSContext), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

    @PostMapping(value = "/addNetwork", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> addParty(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestBody DeviceNetwork deviceNetwork) {
        if (Objects.nonNull(sensoraaSContext)) {
            sensorAsAPIService.addNetwork(deviceNetwork, sensoraaSContext);
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

}
