// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.AssignNetworksAndDevicesDTO;
import org.none.lift.uigateway.dtos.AuthenticationRequest;
import org.none.lift.uigateway.dtos.AuthenticationResponse;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.services.*;
import org.none.lift.uigateway.util.AuthUtility;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sensoraas_api.api.Privileges;
import sensoraas_api.api.Roles;
import sensoraas_api.api.SensoraaSContext;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway")
public class UserController {

    private final AuthenticationService authenticationService;
    private final SensorAsAPIService sensorAsAPIService;
    private final SensorAsAPITenancyService sensorAsAPITenancyService;

    private final AuthUtility authUtility;

    private final UserService userService;

    private final LoginService loginService;

    private final JwtService jwtService;

    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }

    @PostMapping("/refresh-token")
    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        authenticationService.refreshToken(request, response);
    }

    @GetMapping("/test")
    public String callClient(HttpServletRequest request, HttpServletResponse response) {
        //sensorAsAPIService.callClient("LIFT123", "admin", Roles.API_ADMIN);
        return "hello";
    }

    @GetMapping("/getEncryptedPassword")
    public String getEncryptedPassword(@RequestParam String password) {
        return authUtility.getEncryptedPassword(password);
    }

    @GetMapping("fetchAllRolesForUser")
    public ResponseEntity<Object> fetchAllRolesForUser(@RequestParam("userName") String userName) {
        return ResponseEntity.ok(userService.fetchAllRolesForUser(userName));
    }

    @PostMapping("/generateToken")
    public ResponseEntity<Object> generateToken(@RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(loginService.generateToken(request));
    }

    @GetMapping("/fetchAllUsers")
    public ResponseEntity<Object> fetchAllUsers(@RequestAttribute(value = "sensoraaSContext", required = false) SensoraaSContext sensoraaSContext) {
        if (Objects.nonNull(sensoraaSContext))
            return ResponseEntity.ok(userService.fetchAllUsers());
//            return ResponseEntity.ok(sensorAsAPITenancyService.fetchAllUsers());
        else
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
    }

    @GetMapping("/getRoleTypes")
    public ResponseEntity<Object> getRoleTypes(HttpServletRequest request) {
        String roleType = jwtService.getAllClaimsFromToken(request.getHeader("Authorization").replace("Bearer ", "")).get("roles").toString();
        List<String> eligibleRoles = Arrays.stream(Roles.values()).map(roles -> roles.toString()).collect(Collectors.toList());
        eligibleRoles.removeIf(role -> role.equalsIgnoreCase("TENANCY"));
        if (!roleType.equalsIgnoreCase("API_ADMIN")) {
            eligibleRoles.removeIf(role -> role.equalsIgnoreCase("API_ADMIN"));
        }
        return ResponseEntity.ok(new ResponseObject(eligibleRoles, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
    }

    @GetMapping("/getPrivileges")
    public ResponseEntity<Object> getPrivileges() {
        return ResponseEntity.ok(new ResponseObject(Privileges.values(), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
    }

    @GetMapping("fetchDetailedUserDetails")
    public ResponseEntity<Object> fetchDetailedUserDetails(@RequestParam("details") String details) {
        return ResponseEntity.ok(userService.fetchDetailedUserDetails(details));
    }

    @GetMapping("getDashboardData")
    public ResponseEntity<Object> getDashboardData(@RequestParam("rolename") String rolename) {
        return ResponseEntity.ok(userService.getDashboardData(rolename));
    }

    @GetMapping("/fetchAllParties")
    public ResponseEntity<Object> fetchAllParties() {
        return ResponseEntity.ok(userService.fetchAllParties());
    }

    @GetMapping("/fetchNetworkDeviceMapping")
    public ResponseEntity<Object> fetchNetworkDeviceMapping(@RequestParam("details") String details) {
        return ResponseEntity.ok(userService.fetchNetworkDeviceMapping(details));
    }

    @PostMapping("/assignNetworkAndDevice")
    public ResponseEntity<Object> assignNetworkAndDevice(@RequestAttribute(value = "sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestBody List<AssignNetworksAndDevicesDTO> requests) {

        requests.forEach(request -> {
            Map<String, List<String>> deviceNetworkMaps = request.getNetworkDevices().stream()
                    .collect(Collectors.toMap(
                            dn -> dn.getNetwork().split("\\|")[0].trim(),
                            dn -> dn.getDevices().stream().map(dev -> dev.split("\\|")[0].trim()).collect(Collectors.toList())
                    ));
            sensorAsAPITenancyService.assignDevicesAndNetworksToPartyRole(request.getRoleName(), deviceNetworkMaps, sensoraaSContext);
        });

        return ResponseEntity.ok(new ResponseObject(ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
    }

    @GetMapping("/fetchAllocatedDevices")
    public ResponseEntity<Object> fetchAllocatedDevices(@RequestParam("details") String details) {
        return ResponseEntity.ok(userService.fetchAllocatedDevices(details));
    }

}
