// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.*;
import org.none.lift.uigateway.dtos.LocationDto;
import org.none.lift.uigateway.dtos.PartyContactDto;
import org.none.lift.uigateway.dtos.PartyRoleDto;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.entity.PartyContact;
import org.none.lift.uigateway.repository.LocationRepository;
import org.none.lift.uigateway.repository.PartyContactRepository;
import org.none.lift.uigateway.repository.PartyRoleRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    Logger logger = LoggerFactory.getLogger(UserService.class);

    private final PartyRoleRepository partyRoleRepository;

    private final PartyContactRepository partyContactRepository;

    private final LocationRepository locationRepository;

    private final ModelMapper modelMapper;

    public ResponseObject fetchAllRolesForUser(String userName) {
        return new ResponseObject(partyRoleRepository.fetchAllRolesForLoggedInUser("email://" + userName).stream()
                .map(partyRole -> modelMapper.map(partyRole, PartyRoleDto.class)).collect(Collectors.toList()), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }

    public Object fetchAllUsers() {
        List<PartyContact> partyContacts = partyContactRepository.findAll();
        if(partyContacts.isEmpty()){
            return new ResponseObject("No Users Found", ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        }else{
            return new ResponseObject(partyContactRepository.findAll().stream()
                    .map(partyContact -> modelMapper.map(partyContact, PartyContactDto.class)).collect(Collectors.toList()), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        }
    }

    public Object fetchDetailedUserDetails(String details) {
        List<Object[]> list = partyRoleRepository.fetchDetailedUserDetails(details);
        Map<String, Set<String>> rolePrivilegesMap = new HashMap<>();
        list.forEach(entry -> {
            if (rolePrivilegesMap.containsKey(entry[0].toString())) {
                rolePrivilegesMap.get(entry[0].toString()).add(entry[1].toString());
            } else {
                Set<String> set = new HashSet<>();
                set.add(entry[1].toString());
                rolePrivilegesMap.put(entry[0].toString(), set);
            }
        });
        return new ResponseObject(rolePrivilegesMap, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }

    public ResponseObject getDashboardData(String rolename) {
        Map<String, Object> dashboardMap = new HashMap<>();
        dashboardMap.put("monitoredDevices", partyRoleRepository.getDeviceCount(rolename));
        dashboardMap.put("monitoredNetworks", partyRoleRepository.getNetworkCount(rolename));
        dashboardMap.put("activeUsers", partyRoleRepository.getUserCount(rolename));
        dashboardMap.put("aiEntitlements", 8);
        List<LocationDto> locations = locationRepository.findAll().stream().map(location -> modelMapper.map(location, LocationDto.class)).collect(Collectors.toList());
        dashboardMap.put("monitoredLocation", locations.size());
        dashboardMap.put("locations", locations);
        return new ResponseObject(dashboardMap, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }

    public Object fetchAllParties() {
        return new ResponseObject(partyContactRepository.fetchAllParties().stream()
                .map(partyContact -> modelMapper.map(partyContact, PartyContactDto.class)).collect(Collectors.toList()), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }

    public Object fetchNetworkDeviceMapping(String details) {
        List<Object[]> list = partyRoleRepository.fetchNetworkDeviceMapping(details);
        Map<String, List<PartyNetworkDeviceDto>> responseMap = new HashMap<>();
        list.forEach(entry -> {
            List<PartyNetworkDeviceDto> l = null;
            if (responseMap.containsKey(entry[1].toString())) {
                l = responseMap.get(entry[1].toString());
            } else {
                l = new ArrayList<>();
            }
            if (Objects.nonNull(entry[2]) && Objects.nonNull(entry[3]))
                l.add(new PartyNetworkDeviceDto(entry[0].toString(), entry[2].toString(), entry[3].toString(), null, null));
            else if (Objects.nonNull(entry[4]) && Objects.nonNull(entry[5]))
                l.add(new PartyNetworkDeviceDto(entry[0].toString(), null, null, entry[4].toString(), entry[5].toString()));
            else
                l.add(new PartyNetworkDeviceDto(entry[0].toString(), null, null, null, null));
            responseMap.put(entry[1].toString(), l);
        });
        return new ResponseObject(responseMap, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }

    public Object fetchAllocatedDevices(String details) {
        List<String> list = partyContactRepository.fetchAllocatedDevices(details);
        return new ResponseObject(list, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }
}
