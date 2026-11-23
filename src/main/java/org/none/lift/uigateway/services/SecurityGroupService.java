// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.dtos.SecurityGroupDto;
import org.none.lift.uigateway.entity.SecurityGroup;
import org.none.lift.uigateway.repository.SecurityGroupRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sensoraas_api.handler.UIDGenerator;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SecurityGroupService {

    Logger logger = LoggerFactory.getLogger(SecurityGroupService.class);

    private final SecurityGroupRepository securityGroupRepository;

    private final ModelMapper modelMapper;

    public Object fetchAllSecurityGroups() {
        return new ResponseObject(securityGroupRepository.findAllSecurityGroups().stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("sgId", item[0]);
            map.put("groupName", item[1]);
            map.put("active", item[2]);
            map.put("createdDate", item[3]);
            map.put("modifiedDate", item[4]);
            map.put("credentialsId", item[5]);
            map.put("deviceId", item[6]);
            return map;
        }).collect(Collectors.toList()), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }

    @Transactional
    public Object update(String sgId, SecurityGroupDto securityGroupDto) {

        ResponseObject responseObject = new ResponseObject();
        responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);

        securityGroupRepository.updateSecurityGroup(sgId, securityGroupDto.getGroupName(), securityGroupDto.getActive(), LocalDateTime.now());

        securityGroupRepository.removeMappingOfSecurityGroupAndDevices(sgId);
        for (String deviceId : securityGroupDto.getDeviceInfo()) {
            securityGroupRepository.insertMappingOfSecurityGroupAndDevices(sgId, deviceId);
        }

        securityGroupRepository.updateSecurityGroupAndCredentials(sgId, securityGroupDto.getCredId());

        return responseObject;
    }

    public Object fetchOne(String sgId) {
        ResponseObject responseObject = new ResponseObject();

        Optional<SecurityGroup> securityGroup = securityGroupRepository.findById(sgId);
        if (securityGroup.isPresent()) {
            SecurityGroupDto securityGroupDto = new SecurityGroupDto();
            List<Object[]> devices = securityGroupRepository.findDevicesBySecurityGroupId(sgId);
            List<String> deviceInfo = new ArrayList<>();
            for (Object[] device : devices) {
                deviceInfo.add(device[0].toString().concat("|").concat(device[1].toString()));
            }

            securityGroupDto.setDeviceInfo(deviceInfo);
            securityGroupDto.setActive(securityGroup.get().getActive());
            List<String> credId = securityGroupRepository.findCredentialsForSecurityGroup(sgId);
            securityGroupDto.setCredId(credId.get(0));
            securityGroupDto.setCreateDate(securityGroup.get().getCreatedDate());
            securityGroupDto.setModifiedDate(securityGroup.get().getModifiedDate());
            responseObject.setResponse(securityGroupDto);
            responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        } else {
            responseObject.setResponseMessage("Unable to find Security Group or Credentials with Security Group Id " + sgId);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
        }
        return responseObject;
    }

    @Transactional
    public Object save(SecurityGroupDto securityGroupDto) {
        ResponseObject responseObject = new ResponseObject();
        responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);

        SecurityGroup securityGroup = new SecurityGroup();
        securityGroup.setSgid(UIDGenerator.getNextUID(SecurityGroup.class));
        securityGroup.setGroupName(securityGroupDto.getGroupName());
        securityGroup.setActive(securityGroupDto.getActive());
        securityGroup.setCreatedDate(LocalDateTime.now());

        securityGroup = securityGroupRepository.save(securityGroup);

        for (String deviceId : securityGroupDto.getDeviceInfo()) {
            securityGroupRepository.insertMappingOfSecurityGroupAndDevices(securityGroup.getSgid(), deviceId);
        }
        securityGroupRepository.insertSecurityGroupAndCredentials(securityGroup.getSgid(), securityGroupDto.getCredId());
        responseObject.setResponse(securityGroup);

        return responseObject;
    }
}
