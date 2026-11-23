// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AuthenticationResponse {

    private String accessToken;
    private String refreshToken;
    private Integer expiresIn;
}
