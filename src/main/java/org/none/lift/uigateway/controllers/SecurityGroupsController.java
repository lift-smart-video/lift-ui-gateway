// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.dtos.SecurityGroupDto;
import org.none.lift.uigateway.services.SecurityGroupService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway/securityGroups")
public class SecurityGroupsController {

    Logger logger = LoggerFactory.getLogger(SecurityGroupsController.class);

    private final SecurityGroupService securityGroupService;

    @GetMapping
    public ResponseEntity<Object> fetchAllSecurityGroups() {
        return ResponseEntity.ok(securityGroupService.fetchAllSecurityGroups());
    }


    @GetMapping("/{sgId}")
    public ResponseEntity<Object> fetchOne(@PathVariable("sgId") String sgId) {
        return ResponseEntity.ok(securityGroupService.fetchOne(sgId));
    }

    @PostMapping
    public ResponseEntity<Object> save(@RequestBody SecurityGroupDto securityGroupDto) {
        return ResponseEntity.ok(securityGroupService.save(securityGroupDto));
    }

    @PutMapping("/{sgId}")
    public ResponseEntity<Object> update(@PathVariable("sgId") String sgId, @RequestBody SecurityGroupDto securityGroupDto) {
        return ResponseEntity.ok(securityGroupService.update(sgId, securityGroupDto));
    }

}
