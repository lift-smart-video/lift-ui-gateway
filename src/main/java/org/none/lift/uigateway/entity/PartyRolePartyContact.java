// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@ToString
@Getter
@Setter
@Entity
@Table(name = "party_role__party_contact")
@IdClass(PartyRolePartyContactId.class)
public class PartyRolePartyContact {

    private static final long serialVersionUID = -3548216318992859981L;

    @Id
    @Column
    private String partyid;

    @Id
    @Column
    private String contactid;

}
