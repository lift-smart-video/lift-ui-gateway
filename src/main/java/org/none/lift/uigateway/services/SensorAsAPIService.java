// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import org.none.lift.uigateway.repository.PartyRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.thrift.TException;
import org.apache.thrift.protocol.TProtocol;
import org.springframework.stereotype.Service;
import sensoraas_api.api.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorAsAPIService {

    private final TProtocol tProtocol;

    private final PartyRoleRepository partyRoleRepository;

    public SensoraaSContext establishContext(String authority, String name, Roles role) {
        SensorAsAService.Client client = new SensorAsAService.Client(tProtocol);

        Party party = new Party();
        party.setName(name);
        party.setRole(role);

        AppOrgRoleContext appOrgRoleContext = new AppOrgRoleContext();
        appOrgRoleContext.setAuthority(authority);
        appOrgRoleContext.setAgent(party);

        var url = "jms://" + "localhost";

        try {
            SensoraaSContext sensoraaSContext = client.establishContext(appOrgRoleContext, url);
            return sensoraaSContext;
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public List<DeviceNetwork> getDeviceNetworks(SensoraaSContext cxt) {
        SensorAsAService.Client client = new SensorAsAService.Client(tProtocol);
        try {
            return client.getDeviceNetworks(cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public List<DeviceInfo> findDevices(SensoraaSContext cxt, DeviceNetwork network, DeviceProfile deviceProfile, DeviceLocation deviceLocation) {
        SensorAsAService.Client client = new SensorAsAService.Client(tProtocol);
        try {
            List<DeviceInfo> list = client.findDevices(deviceProfile, deviceLocation, network, cxt);
            return list;
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public String addDevice(SensoraaSContext cxt, DeviceInfo deviceInfo, DeviceNetwork network) {
        SensorAsAService.Client client = new SensorAsAService.Client(tProtocol);
        String response = "-";
        try {
            response = client.addDevice(deviceInfo, network, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
        return response;
    }

    public void callClient(String authority, String name, Roles role) {

        SensorAsAService.Client client = new SensorAsAService.Client(tProtocol);

        Party party = new Party();
        party.setName(name);
        party.setRole(role);

        AppOrgRoleContext appOrgRoleContext = new AppOrgRoleContext();
        appOrgRoleContext.setAuthority(authority);
        appOrgRoleContext.setAgent(party);

        var url = "jms://" + "localhost";

        try {
            SensoraaSContext sensoraaSContext = client.establishContext(appOrgRoleContext, url);
            log.info("DEVICE TOKEN : {} ", sensoraaSContext.getTokens());

            List<DeviceNetwork> deviceNetworks = client.getDeviceNetworks(sensoraaSContext);

            for (DeviceNetwork deviceNetwork : deviceNetworks) {
                log.info("DEVICE NETWORK : {} ", deviceNetwork.toString());
            }

        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public List<ConnectPath> establishExternalPath(SensoraaSContext sensoraaSContext, String uid) {
        SensorAsAService.Client client = new SensorAsAService.Client(tProtocol);
        try {
            SourceCharacteristics sourceCharacteristics = new SourceCharacteristics();
            sourceCharacteristics.type = SourceType.Stream;
            sourceCharacteristics.format = VideoFormat.V_HD1080;
            sourceCharacteristics.codec = "H_264";
            sourceCharacteristics.protocol = "RTSP";

            List<ConnectPath> connectPaths = client.establishExternalPath(uid, "Stream#1", PathType.STREAM, AccessType.EXCLUSIVE, sourceCharacteristics, sensoraaSContext);
            return connectPaths;
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void addNetwork(DeviceNetwork net, SensoraaSContext cxt) {
        try {
            SensorAsAService.Client client = new SensorAsAService.Client(tProtocol);
            client.addNetwork(net, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public Object getNetworkDevices(String networkId, String roleName) {
        return partyRoleRepository.getNetworkDevices(networkId, roleName).stream().map(item -> {
            Map<String, String> map = new HashMap<>();
            map.put("uid", Objects.nonNull(item[0]) ? item[0].toString() : "");
            map.put("name", Objects.nonNull(item[1]) ? item[1].toString() : "");
            map.put("manufacturer", Objects.nonNull(item[2]) ? item[2].toString() : "");
            map.put("model", Objects.nonNull(item[3]) ? item[3].toString() : "");
            map.put("serial_number", Objects.nonNull(item[4]) ? item[4].toString() : "");
            return map;
        }).collect(Collectors.toList());
    }
}
