// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
public class PartyRoleDto implements Serializable {

    private static final long serialVersionUID = -705317322278983966L;

    private String partyid;

    private String role;

    private String name;

    private Boolean adminVisibility;

    private LocalDateTime created;

    private LocalDateTime deleted;

    private String text;

    private List<String> devices;

    private List<String> networks;

    private List<String> privileges;

    private String status;

}
