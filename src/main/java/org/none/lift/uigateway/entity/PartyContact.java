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

import java.time.LocalDateTime;

@NoArgsConstructor
@ToString
@Getter
@Setter
@Entity
@Table
public class PartyContact {

    private static final long serialVersionUID = -3548217718992859981L;

    @Id
    private String contactid;

    @Column
    private String details;

    @Column
    private Boolean validated;

    @Column
    private Boolean adminVisibility;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime created;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime updated;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime deleted;

    @Column
    private String status;

}
