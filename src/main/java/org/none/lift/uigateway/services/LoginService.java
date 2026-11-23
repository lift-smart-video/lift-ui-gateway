// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.services;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.*;
import org.none.lift.uigateway.entity.Menu;
import org.none.lift.uigateway.repository.MenuRepository;
import org.none.lift.uigateway.repository.PartyRoleRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sensoraas_api.api.Roles;
import sensoraas_api.api.SensoraaSContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoginService {

    Logger logger = LoggerFactory.getLogger(LoginService.class);

    private final PartyRoleRepository partyRoleRepository;
    private final ModelMapper modelMapper;

    private final JwtService jwtService;

    private final MenuRepository menuRepository;

    private final SensorAsAPIService sensorAsAPIService;

    public List<PartyRoleDto> getAllRoles() {
        return partyRoleRepository.findAll().stream()
                .map(partyRole -> modelMapper.map(partyRole, PartyRoleDto.class)).collect(Collectors.toList());
    }

    public ResponseObject generateToken(AuthenticationRequest request) {
        try {
            String inputUserName = request.getUsername();
            request.setUsername("email://" + request.getUsername());
            Object[] list = (Object[]) partyRoleRepository.validateUser(request.getUsername(), request.getRoleName());
            if (Objects.isNull(list)) {
                return new ResponseObject(ApplicationConstants.NO_ACTIVE_USER_FOUND_MESSAGE, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.NO_ACTIVE_USER_FOUND_MESSAGE);
            }
            Roles role = Roles.valueOf(list[0].toString());
            String name = list[1].toString();
            SensoraaSContext context = null;
            try {
                context = sensorAsAPIService.establishContext(request.getPassword(),
                        request.getRoleName(), role);
            } catch (Exception e) {
                return new ResponseObject(ApplicationConstants.INVALID_USERNAME_PASSWORD, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.INVALID_USERNAME_PASSWORD);
            }
            if (Objects.nonNull(context)) {
                Map<String, Object> claims = new HashMap<>();
                claims.put(ApplicationConstants.USER_NAME, inputUserName);
                claims.put(ApplicationConstants.ROLES, role);
                claims.put(ApplicationConstants.ROLE_NAME, name);
                claims.put(ApplicationConstants.AUTHORITY, request.getPassword());
                List<Menu> menus = menuRepository.findAll();
                menus.removeIf(menu -> !role.equals(Roles.API_ADMIN) && menu.getHeading().equalsIgnoreCase("Manage Party"));
                LoginDetailsDTO loginDetailsDTO = new LoginDetailsDTO(jwtService.generateToken(claims, inputUserName),
                        menus.stream().map(menu -> modelMapper.map(menu, MenuDto.class)).collect(Collectors.toList()), role, name, request.getPassword());
                return new ResponseObject(loginDetailsDTO, ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS);
            } else {
                return new ResponseObject(ApplicationConstants.INVALID_USERNAME_PASSWORD, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.INVALID_USERNAME_PASSWORD);
            }
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            return new ResponseObject(e.getMessage(), ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNEXPECTED_ERROR);
        }
    }

}
