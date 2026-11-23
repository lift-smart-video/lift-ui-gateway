// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway;

import fence.util.ConfigurationData;
import jakarta.annotation.PreDestroy;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.TSSLTransportFactory;
import org.apache.thrift.transport.TSocket;
import org.apache.thrift.transport.TTransport;
import org.apache.thrift.transport.TTransportException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import sensoraas_api.agent.AgentManager;
import sensoraas_api.agent.SensoraasAgentHandler;
import sensoraas_api.api.AppOrgRoleContext;
import sensoraas_api.api.SensoraaSContext;
import sensoraas_api.handler.AuthourisationManager;
import sensoraas_api.handler.ObjectLocators;
import sensoraas_api.handler.SensoraaSHandler;
import sensoraas_api.tenancy.SensoraaSTenancyHandler;
import sensoraas_api.tenancy.TenancyManager;

@SpringBootApplication
public class UiGatewayApplication {

    @Value("${apiServer.ip}")
    private String apiServerIP;
    @Value("${apiServer.port}")
    private Integer apiServerPort;
    @Value("${apiServer.isSSL}")
    private Boolean apiServerIsSSL;
    @Value("${apiServer.timeout}")
    private Integer apiServerTimeout;
    @Value("${apiServer.trustStorePath}")
    private String apiServerTrustStorePath;
    @Value("${apiServer.trustStorePass}")
    private String apiServerTrustStorePass;
    @Value("${apiServer.trustStoreType}")
    private String apiServerTrustStoreType;
    @Value("${apiServer.configFilePath}")
    private String configFilePath;

    public static void main(String[] args) {
        SpringApplication.run(UiGatewayApplication.class, args);
    }

    //TODO: MANOJ to load ports dynamically - in-case Camel doesn't works
    @Bean
    public TTransport transport() throws TTransportException {
        if (!apiServerIsSSL) {
            return new TSocket(apiServerIP, apiServerPort);
        } else {
            TSSLTransportFactory.TSSLTransportParameters params = new TSSLTransportFactory.TSSLTransportParameters();
            params.setTrustStore(apiServerTrustStorePath, apiServerTrustStorePass, null, apiServerTrustStoreType);
            return TSSLTransportFactory.getClientSocket(apiServerIP, apiServerPort, apiServerTimeout, params);
        }
    }

    @Bean
    public TProtocol tProtocol(TTransport transport) throws TTransportException {
        if (!apiServerIsSSL) {
            transport.open();
        }
        return new TBinaryProtocol(transport);
    }

    @Bean
    public SensoraaSTenancyHandler sensoraaSTenancyHandler() throws Exception {
        String[] argv = new String[2];
        argv[0] = "-c";
        argv[1] = configFilePath;
        ConfigurationData conf = new ConfigurationData(argv);
        ObjectLocators locator = ObjectLocators.createLocator(conf);
        AuthourisationManager am = new AuthourisationManager(locator);
        SensoraaSHandler sh = new SensoraaSHandler(am);
        TenancyManager tm = new TenancyManager(locator, sh);
        return new SensoraaSTenancyHandler(tm, sh);
    }

    @Bean
    public SensoraasAgentHandler sensoraasAgentHandler() throws Exception {
        String[] argv = new String[2];
        argv[0] = "-c";
        argv[1] = configFilePath;
        ConfigurationData conf = new ConfigurationData(argv);
        ObjectLocators locator = ObjectLocators.createLocator(conf);
        AuthourisationManager am = new AuthourisationManager(locator);
        SensoraaSHandler sh = new SensoraaSHandler(am);
        AgentManager agentManager = new AgentManager(locator, sh);
        return new SensoraasAgentHandler(agentManager, sh);
    }

}
