// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "menu")
public class Menu {

    @Id
    @SequenceGenerator(name = "menu_sequence_generator", sequenceName = "menu_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "menu_sequence_generator")
    @Column(name = "id")
    private Long id;

    @Column(name = "icon")
    private String icon;

    @Column(name = "heading")
    private String heading;

    @Column(name = "order_by")
    private Integer order;

    @Column(name = "link")
    private String link;

    @Column(name = "display")
    private Boolean display;

    @Column(name = "active")
    private Boolean active;

}
