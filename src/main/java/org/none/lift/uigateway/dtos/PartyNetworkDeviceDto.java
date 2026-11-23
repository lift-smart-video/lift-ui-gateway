// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PartyNetworkDeviceDto {

    private static final long serialVersionUID = -705318712278983764L;

    private String partyId;

    private String uid;

    private String deviceName;

    private String netId;

    private String networkId;

}
