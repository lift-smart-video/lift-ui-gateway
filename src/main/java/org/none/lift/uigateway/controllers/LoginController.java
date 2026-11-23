// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.dtos.AuthenticationRequest;
import org.none.lift.uigateway.dtos.AuthenticationResponse;
import org.none.lift.uigateway.services.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway")
public class LoginController {

    private final LoginService loginService;

    @GetMapping("/roles")
    public ResponseEntity<Object> getRoles() {
        return ResponseEntity.ok(loginService.getAllRoles());
    }

    @PostMapping("/login")
    public ResponseEntity<Object> authenticate(@RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(loginService.generateToken(request));
    }

}
