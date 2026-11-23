// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.PartyRoleDto;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.dtos.UserDetailsDto;
import org.none.lift.uigateway.services.SensorAsAPITenancyService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import sensoraas_api.api.PrivilegeSet;
import sensoraas_api.api.Privileges;
import sensoraas_api.api.SensoraaSContext;

import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway/admin")
public class AdminController {

    private final SensorAsAPITenancyService sensorAsAPITenancyService;

    Logger logger = LoggerFactory.getLogger(AdminController.class);

    @PostMapping(value = "addUser", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> addUser(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestBody UserDetailsDto userDetailsDto) {
        if (Objects.nonNull(sensoraaSContext)) {
            sensorAsAPITenancyService.addContact(userDetailsDto.getContactDetails().getDetails(), false, sensoraaSContext);
            sensorAsAPITenancyService.addAuthority(userDetailsDto.getPassword(), userDetailsDto.getContactDetails().getDetails(), sensoraaSContext);
            for (PartyRoleDto role : userDetailsDto.getRoleDetails()) {
                PrivilegeSet privis = new PrivilegeSet();
                if (!CollectionUtils.isEmpty(role.getPrivileges())) {
                    role.getPrivileges().forEach(priv -> privis.addToPrivileges(Privileges.valueOf(priv)));
                }
                switch (role.getRole().toUpperCase()) {
                    case "USER":
                        sensorAsAPITenancyService.addUserRole(role.getName(), userDetailsDto.getContactDetails().getDetails(), privis, sensoraaSContext);
                        break;
                    case "GROUP":
                        sensorAsAPITenancyService.addGroupRole(role.getName(), userDetailsDto.getContactDetails().getDetails(), privis, sensoraaSContext);
                        break;
                    case "APP_PROVIDER":
                        sensorAsAPITenancyService.addApplicationRole(role.getName(), userDetailsDto.getContactDetails().getDetails(), privis, sensoraaSContext);
                        break;
                    default:
                        logger.error("Invalid roletype received in request for : " + role.getName());
                }
                sensorAsAPITenancyService.mapDevicesAndNetworksToPartyRole(role.getName(),
                        role.getNetworks().stream().map(netw -> netw.split("\\|")[0].trim()).collect(Collectors.toList()),
                        role.getDevices().stream().map(devs -> devs.split("\\|")[0].trim()).collect(Collectors.toList()), sensoraaSContext);
            }
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

    @PostMapping(value = "addParty", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> addParty(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestBody UserDetailsDto userDetailsDto) {
        if (Objects.nonNull(sensoraaSContext)) {
            sensorAsAPITenancyService.addContact(userDetailsDto.getContactDetails().getDetails(), false, sensoraaSContext);
            sensorAsAPITenancyService.addAuthority(userDetailsDto.getPassword(), userDetailsDto.getContactDetails().getDetails(), sensoraaSContext);
            PrivilegeSet privis = new PrivilegeSet();
            if (!CollectionUtils.isEmpty(userDetailsDto.getPrivileges())) {
                userDetailsDto.getPrivileges().forEach(priv -> privis.addToPrivileges(Privileges.valueOf(priv)));
            }
            sensorAsAPITenancyService.addTenancy(userDetailsDto.getRoleName(), userDetailsDto.getContactDetails().getDetails(), sensoraaSContext);
            sensorAsAPITenancyService.addPrivileges(userDetailsDto.getRoleName(), privis, sensoraaSContext);
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

}
