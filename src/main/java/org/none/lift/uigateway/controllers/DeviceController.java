// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.controllers;

import org.none.lift.uigateway.constants.ApplicationConstants;
import org.none.lift.uigateway.dtos.DeviceDTO;
import org.none.lift.uigateway.dtos.ResponseObject;
import org.none.lift.uigateway.services.SensorAsAPIService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sensoraas_api.api.*;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ui-gateway")
public class DeviceController {

    Logger logger = LoggerFactory.getLogger(DeviceController.class);

    private final SensorAsAPIService sensorAsAPIService;

    @PostMapping("/devices")
    public ResponseEntity<Object> addDevices(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestBody DeviceDTO deviceDTO) {
        if (Objects.nonNull(sensoraaSContext)) {


            DeviceNetwork deviceNetwork = new DeviceNetwork();
            deviceNetwork.setNetwork_id(deviceDTO.getNetworkId());
            return ResponseEntity.ok(new ResponseObject(sensorAsAPIService.addDevice(sensoraaSContext, deviceDTO, deviceNetwork), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

    @GetMapping("/deviceUnderNetwork")
    public ResponseEntity<Object> getDeviceUnderNetwork(@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext, @RequestParam("network_id") String networkId,
                                                        @RequestParam("cb_visible_0") String cb_visible_0, @RequestParam("cb_visible_1") String cb_visible_1,
                                                        @RequestParam("cb_visible_2") String cb_visible_2) {
        if (Objects.nonNull(sensoraaSContext)) {
            DeviceNetwork deviceNetwork = new DeviceNetwork();
            deviceNetwork.setNetwork_id(networkId);
            return ResponseEntity.ok(new ResponseObject(sensorAsAPIService.findDevices(sensoraaSContext, deviceNetwork, new DeviceProfile(), new DeviceLocation()), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }
    }

    @GetMapping("/filterDevice")
    public ResponseEntity<Object> filterDevice
            (@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext,
             @RequestParam("network_id") String networkId, @RequestParam("features") List<String> features,
             @RequestParam("onvifProfiles") List<String> onvifProfile) {
        if (Objects.nonNull(sensoraaSContext)) {
            DeviceProfile deviceProfile = new DeviceProfile();
            deviceProfile.features = features.stream().map(FeatureSets::valueOf).collect(Collectors.toSet());
            deviceProfile.onvif_profiles = onvifProfile.stream().map(OnvifProfiles::valueOf).collect(Collectors.toSet());
            DeviceNetwork deviceNetwork = new DeviceNetwork();
            deviceNetwork.setNetwork_id(networkId);
            return ResponseEntity.ok(new ResponseObject(sensorAsAPIService.findDevices(sensoraaSContext, deviceNetwork, deviceProfile, new DeviceLocation()), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } else {
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_GENERATE_TOKEN, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_GENERATE_TOKEN));
        }

    }

    @GetMapping("/establishExternalPath")
    public ResponseEntity<Object> establishExternalPath
            (@RequestAttribute("sensoraaSContext") SensoraaSContext sensoraaSContext,
             @RequestParam("uid") String uid) {
        try {
            return ResponseEntity.ok(new ResponseObject(sensorAsAPIService.establishExternalPath(sensoraaSContext, uid), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
//            ConnectPath pathRes = new ConnectPath();
//            pathRes.source_uid = uid;
//            //pathRes.uri = "https://content.uplynk.com/channel/3353345690554b0e8de31bcd6b73fc37.m3u8";
//            pathRes.uri = "rtsp://40.82.204.54:8554/city-traffic";
//            pathRes.type = PathType.STREAM;
//            pathRes.authToken = null;
//            List<ConnectPath> list = new ArrayList<>();
//            list.add(pathRes);
            return ResponseEntity.ok(new ResponseObject(ApplicationConstants.UNABLE_TO_ESTABLISH_EXTERNAL_PATH, ApplicationConstants.RESPONSE_STATUS_FAILURE, ApplicationConstants.UNABLE_TO_ESTABLISH_EXTERNAL_PATH));
        }
    }

    @GetMapping("/getNetworkDevices")
    public ResponseEntity<Object> getNetworkDevices(@RequestParam("networkId") String networkId, @RequestParam("roleName") String roleName) {
        return ResponseEntity.ok(new ResponseObject(sensorAsAPIService.getNetworkDevices(networkId, roleName), ApplicationConstants.RESPONSE_STATUS_SUCCESS, ApplicationConstants.RESPONSE_STATUS_SUCCESS));
    }

}
