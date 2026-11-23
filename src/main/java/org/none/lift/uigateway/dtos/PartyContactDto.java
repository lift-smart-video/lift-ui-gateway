// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class PartyContactDto {

    private static final long serialVersionUID = -705317322278983764L;

    private String contactid;

    private String details;

    private Boolean validated;

    private Boolean adminVisibility;

    private LocalDateTime created;

    private LocalDateTime updated;

    private LocalDateTime deleted;

    private String status;

    private String type;

}
