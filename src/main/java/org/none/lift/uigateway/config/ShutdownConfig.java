// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.config;

import jakarta.annotation.PreDestroy;
import org.apache.thrift.protocol.TProtocol;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ShutdownConfig {

    @Autowired
    TProtocol tProtocol;

    @PreDestroy
    public void cleanup() {
        if (tProtocol.getTransport().isOpen())
            tProtocol.getTransport().close();
    }
}
