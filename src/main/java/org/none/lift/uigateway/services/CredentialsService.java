// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.CredentialsDto;
import org.none.lift.uigateway.dtos.DeviceCredentialsDTO;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.entity.Credentials;
import org.none.lift.uigateway.entity.SecurityGroup;
import org.none.lift.uigateway.repository.CredentialsRepository;
import org.none.lift.uigateway.repository.SecurityGroupRepository;
import jakarta.persistence.Tuple;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sensoraas_api.handler.UIDGenerator;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CredentialsService {

    Logger logger = LoggerFactory.getLogger(CredentialsService.class);

    private final CredentialsRepository credentialsRepository;
    private final SecurityGroupRepository securityGroupRepository;

    private final ModelMapper modelMapper;

    public Object fetchAllCredentials() {
        return new ResponseObject(credentialsRepository.findAllDeviceCredentials().stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("credId", item[0]);
            map.put("userId", item[1]);
            map.put("password", item[2]);
            map.put("active", item[3]);
            map.put("createdDate", item[4]);
            map.put("modifiedDate", item[5]);
            map.put("deviceId", item[6]);
            map.put("deviceName", item[7]);

//            List<Object[]> devices = credentialsRepository.findDeviceByCredentialsId(String.valueOf(item[0]));
//            Object[] device = !devices.isEmpty() ? devices.get(0) : null;
//            map.put("deviceId", device != null ? device[0] : null);
//            map.put("deviceName", device != null ? device[1] : null);
            return map;
        }).collect(Collectors.toList()), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
    }

    public Object fetchOne(String credId) {
        ResponseObject responseObject = new ResponseObject();

        Optional<Credentials> credentials = credentialsRepository.findById(credId);
        if (credentials.isPresent()) {
            List<Object[]> devices = credentialsRepository.findDeviceByCredentialsId(credId);
            CredentialsDto credentialsDto = new CredentialsDto();
            if (!devices.isEmpty()) {
                Object[] device = devices.get(0);
//                credentialsDto.setDeviceId(device[0].toString());
//                credentialsDto.setDeviceName(device[1].toString());
            }
            credentialsDto.setActive(credentials.get().getActive());
            credentialsDto.setPassword(credentials.get().getPassword());
            credentialsDto.setUserId(credentials.get().getUserid());
            credentialsDto.setCredId(credentials.get().getCredid());
            credentialsDto.setCreatedDate(credentials.get().getCreatedDate());
            credentialsDto.setModifiedDate(credentials.get().getModifiedDate());
            responseObject.setResponse(credentialsDto);
            responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        } else {
            responseObject.setResponseMessage("Unable to find Credentials with Id " + credId);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
        }
        return responseObject;
    }

    public Object fetchByDeviceId(String deviceId) {
        ResponseObject responseObject = new ResponseObject();

        List<Tuple> credentials = credentialsRepository.findByDeviceId(deviceId);
        if (!credentials.isEmpty()) {

            List<CredentialsDto> credentialsDto = credentials.stream()
                    .map(t -> new CredentialsDto(
                            t.get(0, String.class),
                            t.get(1, String.class),
                            t.get(2, String.class),
                            t.get("class", Short.class),
                            t.get("created_date", Timestamp.class),
                            t.get("modified_date", Timestamp.class),
                            t.get("active", Boolean.class)
                    ))
                    .collect(Collectors.toList());

            DeviceCredentialsDTO deviceCredentialsDTO = new DeviceCredentialsDTO();
            deviceCredentialsDTO.setCredentialsDtos(credentialsDto);
            deviceCredentialsDTO.setDeviceId(deviceId);

            responseObject.setResponse(deviceCredentialsDTO);
            responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        } else {
            responseObject.setResponseMessage("Unable to find Credentials for Device " + deviceId);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
        }
        return responseObject;
    }

    public Object fetchBySecurityGroupId(String sgId) {
        ResponseObject responseObject = new ResponseObject();
        DeviceCredentialsDTO deviceCredentialsDTO = new DeviceCredentialsDTO();

        Optional<SecurityGroup> securityGroup = securityGroupRepository.findById(sgId);
        if (securityGroup.isPresent()) {
            deviceCredentialsDTO.setSecurityGroupName(securityGroup.get().getGroupName());
            logger.info("Group Name Updated");
        } else {
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
            responseObject.setResponseMessage("Invalid Security Group Id");
            return responseObject;
        }

        List<String> existingCreds = securityGroupRepository.findCredentialsForSecurityGroup2(sgId);
        List<CredentialsDto> credentialsDtos = new ArrayList<>();
        if (!existingCreds.isEmpty()) {
            existingCreds.forEach(e -> {
                Optional<Credentials> credentials = credentialsRepository.findById(e);
                if (credentials.isPresent()) {
                    CredentialsDto credentialsDto = modelMapper.map(credentials.get(), CredentialsDto.class);
                    credentialsDtos.add(credentialsDto);
                }
            });
        }
        List<Object[]> devices = securityGroupRepository.findDevicesBySecurityGroupId(sgId);
        List<String> deviceInfo = new ArrayList<>();
        for (Object[] device : devices) {
            deviceInfo.add(device[0].toString());
        }
        deviceCredentialsDTO.setSgId(sgId);
        deviceCredentialsDTO.setDeviceInfoList(deviceInfo);
        deviceCredentialsDTO.setCredentialsDtos(credentialsDtos);
        responseObject.setResponse(deviceCredentialsDTO);
        return responseObject;
    }

    public boolean isExists(String deviceId) {
        return credentialsRepository.existsByDeviceId(deviceId) > 0;
    }

    public boolean isExistsByDeviceId(String deviceId) {
        return credentialsRepository.existsByDeviceId2(deviceId) > 0;
    }

    @Transactional
    public Object save(CredentialsDto credentialsDto) {
        ResponseObject responseObject = new ResponseObject();
        responseObject.setResponse(credentialsDto);
        responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);

        Credentials credentials = new Credentials();
        credentials.setCredid(UIDGenerator.getNextUID(Credentials.class));
        credentials.setActive(credentialsDto.getActive());
        credentials.setUserid(credentialsDto.getUserId());
        credentials.setPassword(credentialsDto.getPassword());
        credentials.setCreatedDate(LocalDateTime.now());
        credentials = credentialsRepository.save(credentials);

//        if (credentialsDto.getDeviceId() != null)
//            credentialsRepository.mapDeviceAndCredentials(credentialsDto.getDeviceId(), credentials.getCredid());

        responseObject.setResponse(credentials);

        return responseObject;
    }

    @Transactional
    public Object saveByDeviceOrSecurityGroup(DeviceCredentialsDTO deviceCredentialsDTO) {
        ResponseObject responseObject = new ResponseObject();
        responseObject.setResponse(deviceCredentialsDTO);
        responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);

        String securityGroupId = null;

        if (Objects.nonNull(deviceCredentialsDTO.getSecurityGroupName()) && Objects.isNull(deviceCredentialsDTO.getDeviceId())) {
            logger.info("Saving Security Group");
            SecurityGroup securityGroup = new SecurityGroup();
            securityGroup.setCreatedDate(LocalDateTime.now());
            securityGroup.setSgid(UIDGenerator.getNextUID(SecurityGroup.class));
            securityGroup.setGroupName(deviceCredentialsDTO.getSecurityGroupName());
            securityGroup.setActive(Boolean.TRUE);
            securityGroupRepository.save(securityGroup);
            securityGroupId = securityGroup.getSgid();
            if (Objects.isNull(securityGroupId)) {
                responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
                responseObject.setResponseMessage("Unable to save Security Group");
                return responseObject;
            }

            logger.info("Mapping Security Group and Devices");
            for (String deviceInfo : deviceCredentialsDTO.getDeviceInfoList()) {
                securityGroupRepository.insertMappingOfSecurityGroupAndDevices(securityGroupId, deviceInfo.split("\\|")[0].trim());
            }
        }

        List<Credentials> credentialsList = new ArrayList<>();
        credentialsList = modelMapper.map(deviceCredentialsDTO.getCredentialsDtos(), new TypeToken<List<Credentials>>() {
        }.getType());
        if (!credentialsList.isEmpty()) {
            credentialsList.forEach(e -> {
                e.setCredid(UIDGenerator.getNextUID(Credentials.class));
                e.setCreatedDate(LocalDateTime.now());
            });
        }
        credentialsList = credentialsRepository.saveAll(credentialsList);

        for (Credentials credentials : credentialsList) {
            credentialsRepository.mapDeviceAndCredentialsAndSecurityGroup(deviceCredentialsDTO.getDeviceId(), credentials.getCredid(), securityGroupId);
        }
        List<CredentialsDto> updateCredentialsDTOs = modelMapper.map(credentialsList, new TypeToken<List<CredentialsDto>>() {
        }.getType());

        deviceCredentialsDTO.setCredentialsDtos(updateCredentialsDTOs);
        deviceCredentialsDTO.setSgId(securityGroupId);
        responseObject.setResponse(deviceCredentialsDTO);

        return responseObject;
    }

    @Transactional
    public Object updateByDevice(String credId, CredentialsDto credentialsDto) {
        ResponseObject responseObject = new ResponseObject();
        Optional<Credentials> credentials = credentialsRepository.findById(credId);

        if (credentials.isPresent()) {
            Credentials cred = credentials.get();
            cred.setActive(credentialsDto.getActive());
            cred.setUserid(credentialsDto.getUserId());
            cred.setPassword(credentialsDto.getPassword());
            cred.setModifiedDate(LocalDateTime.now());
            credentialsRepository.save(cred);
            responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            responseObject.setResponse(credentials);
        } else {
            responseObject.setResponseMessage("Unable to find Credentials with Id " + credId);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
        }

        return responseObject;
    }

    @Transactional
    public Object updateByDeviceId(String deviceId, DeviceCredentialsDTO deviceCredentialsDTO) {
        ResponseObject responseObject = new ResponseObject();

        responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);

        if (deviceCredentialsDTO.getCredentialsDtos().isEmpty()) {
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
            responseObject.setResponseMessage("Credentials is required, either for ADMIN or USER.");
            return responseObject;
        }
        List<Tuple> existingCreds = credentialsRepository.findByDeviceId(deviceId);

        credentialsRepository.removeDeviceAndCredentialsMapping(deviceId);

        if (!existingCreds.isEmpty()) {
            List<CredentialsDto> credentialsDto = existingCreds.stream()
                    .map(t -> new CredentialsDto(
                            t.get(0, String.class),
                            t.get(1, String.class),
                            t.get(2, String.class),
                            t.get("class", Short.class)
                    ))
                    .collect(Collectors.toList());

            credentialsDto.forEach(e -> {
                credentialsRepository.deleteById(e.getCredId());
            });
        }
        List<Credentials> credentialsList = new ArrayList<>();
        for (CredentialsDto credentialsDto : deviceCredentialsDTO.getCredentialsDtos()) {
            Credentials credentials = modelMapper.map(credentialsDto, Credentials.class);
            credentials.setCredid(UIDGenerator.getNextUID(Credentials.class));
            credentials.setModifiedDate(LocalDateTime.now());
            credentialsRepository.save(credentials);
            credentialsList.add(credentials);
        }

        for (Credentials credentials : credentialsList) {
            credentialsRepository.mapDeviceAndCredentialsAndSecurityGroup(deviceId, credentials.getCredid(), null);
            responseObject.setResponse(credentialsList);
        }
        List<CredentialsDto> credentialsDtos = modelMapper.map(credentialsList, new TypeToken<List<CredentialsDto>>() {
        }.getType());

        responseObject.setResponse(credentialsDtos);

        return responseObject;
    }

    @Transactional
    public Object updateBySecurityGroupId(String sgId, DeviceCredentialsDTO deviceCredentialsDTO) {
        logger.info("Update Credentials and Device By SecurityGroupId");
        ResponseObject responseObject = new ResponseObject();
        responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
        responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);

        Optional<SecurityGroup> securityGroup = securityGroupRepository.findById(sgId);
        if (securityGroup.isPresent()) {
            securityGroup.get().setGroupName(deviceCredentialsDTO.getSecurityGroupName());
            securityGroupRepository.save(securityGroup.get());
            logger.info("Group Name Updated");
        } else {
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
            responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_FAILURE);
            return responseObject;
        }

        List<String> existingCreds = securityGroupRepository.findCredentialsForSecurityGroup2(sgId);

        List<Credentials> credentialsList = new ArrayList<>();
        //Delete existing devices mapped in security Group
        securityGroupRepository.removeMappingOfCredentialsAndDevices2(sgId);
        securityGroupRepository.removeMappingOfSecurityGroupAndDevices(sgId);

        if (!existingCreds.isEmpty()) {
            existingCreds.forEach(credentialsRepository::deleteById);
        }

        for (CredentialsDto credentialsDto : deviceCredentialsDTO.getCredentialsDtos()) {
            Credentials credentials = modelMapper.map(credentialsDto, Credentials.class);
            credentials.setCredid(UIDGenerator.getNextUID(Credentials.class));
            credentials.setModifiedDate(LocalDateTime.now());
            credentials.setCreatedDate(credentialsDto.getCreatedDate());
            credentialsList.add(credentialsRepository.save(credentials));
        }

        for (String deviceInfo : deviceCredentialsDTO.getDeviceInfoList()) {
            securityGroupRepository.insertMappingOfSecurityGroupAndDevices(sgId, deviceInfo.split("\\|")[0].trim());
        }
        for (Credentials credentials : credentialsList) {
            credentialsRepository.mapDeviceAndCredentialsAndSecurityGroup(null, credentials.getCredid(), sgId);
            responseObject.setResponse(credentialsList);
        }
        List<CredentialsDto> credentialsDtos = modelMapper.map(credentialsList, new TypeToken<List<CredentialsDto>>() {
        }.getType());

        deviceCredentialsDTO.setCredentialsDtos(credentialsDtos);
        responseObject.setResponse(deviceCredentialsDTO);
        logger.info("Credentials Updated");
        return responseObject;
    }

    @Transactional
    public Object deleteByDeviceId(String deviceId) {
        ResponseObject responseObject = new ResponseObject();

        List<Tuple> credentials = credentialsRepository.findByDeviceId(deviceId);
        if (!credentials.isEmpty()) {
            List<CredentialsDto> credentialsDtos = credentials.stream()
                    .map(t -> new CredentialsDto(
                            t.get(0, String.class),
                            t.get(1, String.class),
                            t.get(2, String.class),
                            t.get("class", Short.class),
                            t.get("created_date", Timestamp.class),
                            t.get("modified_date", Timestamp.class),
                            t.get("active", Boolean.class)
                    ))
                    .collect(Collectors.toList());

            credentialsRepository.removeDeviceAndCredentialsMapping(deviceId);

            for (CredentialsDto credentialsDto : credentialsDtos) {
                credentialsRepository.deleteById(credentialsDto.getCredId());
            }
            responseObject.setResponseMessage("Credentials delete for Device Id: " + deviceId);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            return responseObject;
        } else {
            responseObject.setResponseMessage("Unable to find any credentials for Device Id: " + deviceId);
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
            return responseObject;
        }
    }

    @Transactional
    public Object deleteBySecurityGroupId(String sgId) {
        logger.info("Deleting Credentials for Security Group with Id: {}", sgId);
        ResponseObject responseObject = new ResponseObject();

        Optional<SecurityGroup> securityGroup = securityGroupRepository.findById(sgId);
        if (securityGroup.isPresent()) {
            List<String> existingCreds = securityGroupRepository.findCredentialsForSecurityGroup2(sgId);
            securityGroupRepository.removeMappingOfCredentialsAndDevices2(sgId);
            securityGroupRepository.removeMappingOfSecurityGroupAndDevices(sgId);
            securityGroupRepository.delete(securityGroup.get());
            if (!existingCreds.isEmpty()) {
                existingCreds.forEach(credentialsRepository::deleteById);
            }
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            responseObject.setResponseMessage(ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            return responseObject;
        } else {
            responseObject.setResponseStatus(ApplicationConstants.RESPONSE_STATUS_FAILURE);
            responseObject.setResponseMessage("Unable to find any Security Group with Id: " + sgId);
            return responseObject;
        }
    }

}