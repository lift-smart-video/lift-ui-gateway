// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.entity;

import org.none.lift.uigateway.enums.AccessClass;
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
public class Credentials {

    private static final long serialVersionUID = -3548217618792859981L;

    @Id
    private String credid;

    @Column
    private String userid;

    @Column
    private String password;

    @Column(name = "class")
    private AccessClass accessClass;

    @Column
    private Boolean active;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime createdDate;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime modifiedDate;

}
