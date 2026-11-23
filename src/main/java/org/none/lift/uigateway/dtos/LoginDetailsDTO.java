// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.*;
import sensoraas_api.api.Roles;

import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LoginDetailsDTO {

    private String token;

    private List<MenuDto> menus;

    private Roles role;

    private String roleName;

    private String authority;

}
