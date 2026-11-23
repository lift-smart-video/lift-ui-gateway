// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.dtos;

import lombok.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsDto {

    private PartyContactDto contactDetails;

    private String password;

    private List<PartyRoleDto> roleDetails;

    private String roleName;

    private List<String> privileges;

//    private String contactId;
//
//    private String username;
//
//    private String roleType;
//
//    private String roleName;
//
//    private String status;
//
//    private Set<String> privileges = new HashSet<>();
//
//    private Set<String> networks = new HashSet<>();
//
//    private Set<String> devices = new HashSet<>();

}
