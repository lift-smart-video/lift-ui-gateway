// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

@NoArgsConstructor
@ToString
@Getter
@Setter
@Entity
@Table
public class PartyRole implements Serializable {

    private static final long serialVersionUID = -3548216898992859981L;

    @Id
    private String partyid;

    @Column
    private String role;

    @Column
    private String name;

    @Column
    private Boolean adminVisibility;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime created;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime deleted;

    @Column
    private String status;

}
