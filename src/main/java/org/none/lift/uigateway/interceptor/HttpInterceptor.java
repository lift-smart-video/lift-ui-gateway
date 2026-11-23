// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.interceptor;

import org.none.lift.uigateway.services.JwtService;
import org.none.lift.uigateway.services.SensorAsAPIService;
import org.none.lift.uigateway.services.SensorAsAPITenancyService;
import org.none.lift.uigateway.services.SensorAsAgentService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import sensoraas_api.api.Roles;
import sensoraas_api.api.SensoraaSContext;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class HttpInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;

    private final SensorAsAPIService sensorAsAPIService;

    private final SensorAsAPITenancyService sensorAsAPITenancyService;

    private final SensorAsAgentService sensorAsAgentService;

    public static final String ALLOWED_URLS = "/ui-gateway/roles,/ui-gateway/login,/ui-gateway/getEncryptedPassword,/ui-gateway/test";

    public static final String SWAGGER_URLS = "/swagger";
    public static final String THRIFT_INDEPENDENT_CALLS = "/ui-gateway/fetchAllRolesForUser,/ui-gateway/getRoleTypes,/ui-gateway/getPrivileges,/ui-gateway/fetchDetailedUserDetails,/ui-gateway/getDashboardData,/ui-gateway/fetchAllParties,/ui-gateway/fetchAllCredentials,/ui-gateway/fetchAllSecurityGroups,/ui-gateway/fetchAllAgentConfigurations,/ui-gateway/fetchAllocatedDevices,/ui-gateway/getNetworkDevices";

    Logger logger = LoggerFactory.getLogger(HttpInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (Arrays.asList(ALLOWED_URLS.split(",")).contains(request.getRequestURI())) {
            logger.debug("Non authenticated URL(s) : {}", request.getRequestURI());
            return true;
        } else if (request.getRequestURI().contains(SWAGGER_URLS) || request.getRequestURI().contains("v3/api-docs")) {
            logger.debug("Swagger URL(s) : {}", request.getRequestURI());
            return true;
        } else {
            if (StringUtils.hasText(request.getHeader("Authorization"))) {
                String authToken = request.getHeader("Authorization").replace("Bearer ", "");
                String username = request.getHeader("username");
                if (jwtService.isTokenValid(authToken, username)) {
                    if (Arrays.asList(THRIFT_INDEPENDENT_CALLS.split(",")).contains(request.getRequestURI())) {
                        return true;
                    }
                    if (request.getRequestURI().startsWith("/ui-gateway/admin")
                    || request.getRequestURI().startsWith("/ui-gateway/credentials")
                    || request.getRequestURI().startsWith("/ui-gateway/fetchAllUsers")
                    || request.getRequestURI().startsWith("/ui-gateway/assignNetworkAndDevice")) {
                        request.setAttribute("sensoraaSContext", getSensoraaSTenancyContext(authToken));
                    } else if (request.getRequestURI().startsWith("/ui-gateway/agent")) {
                        request.setAttribute("sensoraaSContext", getSensoraaSAgentContext(authToken));
                    } else {
                        request.setAttribute("sensoraaSContext", getSensoraaSContext(authToken));
                    }
                    return true;
                } else {
                    logger.error("JWT Token is invalid.");
                    return false;
                }
            } else {
                logger.error("No Authorization Header found in request");
                return false;
            }
        }
    }

    private SensoraaSContext getSensoraaSContext(String authToken) {
        Claims claims = jwtService.getAllClaimsFromToken(authToken);
        return sensorAsAPIService.establishContext(claims.get("authority", String.class),
                claims.get("roleName", String.class), Roles.valueOf(claims.get("roles", String.class)));
    }

    private SensoraaSContext getSensoraaSTenancyContext(String authToken) {
        Claims claims = jwtService.getAllClaimsFromToken(authToken);
        return sensorAsAPITenancyService.establishContext(claims.get("authority", String.class),
                claims.get("roleName", String.class), Roles.valueOf(claims.get("roles", String.class)));
    }

    private SensoraaSContext getSensoraaSAgentContext(String authToken) {
        Claims claims = jwtService.getAllClaimsFromToken(authToken);
        return sensorAsAgentService.establishContext(claims.get("authority", String.class),
                claims.get("roleName", String.class), Roles.valueOf(claims.get("roles", String.class)));
    }

}
