// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.thrift.TException;
import org.springframework.stereotype.Service;
import sensoraas_api.api.*;
import sensoraas_api.tenancy.SensoraaSTenancyHandler;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorAsAPITenancyService {

    private final SensoraaSTenancyHandler sensoraaSTenancyHandler;

    public SensoraaSContext establishContext(String authority, String name, Roles role) {
        Party party = new Party();
        party.setName(name);
        party.setRole(role);

        AppOrgRoleContext appOrgRoleContext = new AppOrgRoleContext();
        appOrgRoleContext.setAuthority(authority);
        appOrgRoleContext.setAgent(party);
        try {
            SensoraaSContext sensoraaSContext = sensoraaSTenancyHandler.establishContext(appOrgRoleContext, null);
            return sensoraaSContext;
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void addContact(String value, boolean validated, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.addContact(value, validated, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void addUserRole(String name, String contact, PrivilegeSet privs, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.addUserRole(name, contact, privs, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void addAuthority(String password, String contact, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.addAuthority(password, contact, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void mapDevicesAndNetworksToPartyRole(String role, List<String> networks, List<String> devices, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.mapDevicesAndNetworksToPartyRole(role, networks, devices, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

//    public void deleteDevicesAndNetworksToPartyRole(String role, List<String> networks, List<String> devices, SensoraaSContext cxt) {
//        try {
//            sensoraaSTenancyHandler.deleteExistingDevicesAndNetworksToPartyRole(role, networks, devices, cxt);
//        } catch (TException e) {
//            throw new RuntimeException(e);
//        }
//    }

    public void assignDevicesAndNetworksToPartyRole(String role, Map<String, List<String>> networkDeviceMaps, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.assignDevicesAndNetworksToPartyRole(role, networkDeviceMaps, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void addGroupRole(String name, String contact, PrivilegeSet privs, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.addGroupRole(name, contact, privs, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void addApplicationRole(String name, String contact, PrivilegeSet privs, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.addApplicationRole(name, contact, privs, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void addTenancy(String name, String manager, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.addTenancy(name, manager, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

    public void addPrivileges(String role, PrivilegeSet privs, SensoraaSContext cxt) {
        try {
            sensoraaSTenancyHandler.addPrivileges(role, privs, cxt);
        } catch (TException e) {
            throw new RuntimeException(e);
        }
    }

}
