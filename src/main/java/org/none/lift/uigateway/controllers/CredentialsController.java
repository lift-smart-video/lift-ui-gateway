// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.CredentialsDto;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.services.CredentialsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway/credentials")
public class CredentialsController {

    Logger logger = LoggerFactory.getLogger(CredentialsController.class);

    private final CredentialsService credentialsService;

    @GetMapping
    public ResponseEntity<Object> fetchAll() {
        return ResponseEntity.ok(credentialsService.fetchAllCredentials());
    }

    @GetMapping("/{credId}")
    public ResponseEntity<Object> fetchOne(@PathVariable("credId") String credId) {
        return ResponseEntity.ok(credentialsService.fetchOne(credId));
    }

    @PostMapping
    public ResponseEntity<Object> save(@RequestBody CredentialsDto credentialsDto) {
//        if (credentialsDto.getDeviceId() != null && credentialsService.isExists(credentialsDto.getDeviceId())) {
//            return ResponseEntity.ok(new ResponseObject("Credentials already available for the device.", ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.RESPONSE_STATUS_FAILURE));
//        } else {
            return ResponseEntity.ok(credentialsService.save(credentialsDto));
//        }
    }

    @PutMapping("/{credId}")
    public ResponseEntity<Object> update(@PathVariable("credId") String credId, @RequestBody CredentialsDto credentialsDto) {
        return ResponseEntity.ok("ok");
    }

}
