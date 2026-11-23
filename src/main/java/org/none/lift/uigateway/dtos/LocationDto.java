// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LocationDto implements Serializable {

    private static final long serialVersionUID = -705317332178983966L;

    private String locid;

    private String type;

    private String point;

    private String value;

}
