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
public class MenuDto {

    private Long id;

    private String icon;

    private String heading;

    private Integer order;

    private String link;

    private Boolean display;

    private Boolean active;

}
