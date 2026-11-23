// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.DeviceCredentialsDTO;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.services.CredentialsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway/credentials/v2")
public class CredentialsControllerV2 {

    Logger logger = LoggerFactory.getLogger(CredentialsControllerV2.class);

    private final CredentialsService credentialsService;

    @GetMapping
    public ResponseEntity<Object> fetchAll() {
        return ResponseEntity.ok(credentialsService.fetchAllCredentials());
    }

    @GetMapping("/devices/{deviceId}")
    public ResponseEntity<Object> findByDeviceId(@PathVariable("deviceId") String deviceId) {
        return ResponseEntity.ok(credentialsService.fetchByDeviceId(deviceId));
    }
    @GetMapping("/securityGroup/{sgId}")
    public ResponseEntity<Object> findBySecurityGroupId(@PathVariable("sgId") String sgId) {
        return ResponseEntity.ok(credentialsService.fetchBySecurityGroupId(sgId));
    }
    @DeleteMapping("/devices/{deviceId}")
    public ResponseEntity<Object> deleteByDeviceId(@PathVariable("deviceId") String deviceId) {
        return ResponseEntity.ok(credentialsService.deleteByDeviceId(deviceId));
    }
    @DeleteMapping("/securityGroup/{sgId}")
    public ResponseEntity<Object> deleteBySecurityGroup(@PathVariable("sgId") String sgId) {
        return ResponseEntity.ok(credentialsService.deleteBySecurityGroupId(sgId));
    }

    @PostMapping
    public ResponseEntity<Object> save(@RequestBody DeviceCredentialsDTO deviceCredentialsDTO) {
        if (deviceCredentialsDTO.getDeviceId() != null && credentialsService.isExistsByDeviceId(deviceCredentialsDTO.getDeviceId())) {
            return ResponseEntity.ok(new ResponseObject("Credentials already available for the device.", ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.RESPONSE_STATUS_FAILURE));
        } else {
            if (Objects.isNull(deviceCredentialsDTO.getDeviceId()) && Objects.isNull(deviceCredentialsDTO.getSecurityGroupName())) {
                ResponseObject responseObject = new ResponseObject();
                responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
                responseObject.setResponseMessage("Invalid Request Received");
                return ResponseEntity.badRequest().body(responseObject);
            }
            if (Objects.nonNull(deviceCredentialsDTO.getSecurityGroupName()) && deviceCredentialsDTO.getDeviceInfoList().isEmpty()) {
                ResponseObject responseObject = new ResponseObject();
                responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
                responseObject.setResponseMessage("Device List cannot be empty when saving Security Group credentials.");
                return ResponseEntity.badRequest().body(responseObject);
            }
            return ResponseEntity.ok(credentialsService.saveByDeviceOrSecurityGroup(deviceCredentialsDTO));
        }
    }

    @PutMapping("/device/{deviceId}")
    public ResponseEntity<Object> updateByDeviceId(@PathVariable("deviceId") String deviceId, @RequestBody DeviceCredentialsDTO deviceCredentialsDTO) {
        return ResponseEntity.ok(credentialsService.updateByDeviceId(deviceId, deviceCredentialsDTO));
    }

    @PutMapping("/securityGroups/{sgId}")
    public ResponseEntity<Object> updateBySecurityGroupId(@PathVariable("sgId") String securityGroupId, @RequestBody DeviceCredentialsDTO deviceCredentialsDTO) {
        return ResponseEntity.ok(credentialsService.updateBySecurityGroupId(securityGroupId, deviceCredentialsDTO));
    }

}
