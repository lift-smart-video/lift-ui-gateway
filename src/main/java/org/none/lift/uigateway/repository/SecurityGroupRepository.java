// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.repository;

import org.none.lift.uigateway.entity.SecurityGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SecurityGroupRepository extends JpaRepository<SecurityGroup, String> {

    @Query(nativeQuery = true, value = "select sg.sgid, sg.group_name, sg.active, sg.created_date, sg.modified_date, sgc.credentials_id, sgd.device_id from security_group sg left join security_group__credentials sgc on sg.sgid = sgc.security_group_id left join security_group__device_info sgd on sg.sgid = sgd.security_group_id")
    List<Object[]> findAllSecurityGroups();

    /**
     * Return
     *
     * @param sgId
     * @param groupName
     * @param active
     * @param modifiedDate
     */
    @Modifying
    @Query(value = "UPDATE security_group SET group_name = :groupName, active = :active, modified_date = :modifiedDate WHERE sgid = :sgId", nativeQuery = true)
    void updateSecurityGroup(@Param("sgId") String sgId, @Param("groupName") String groupName, @Param("active") Boolean active, @Param("modifiedDate") LocalDateTime modifiedDate);
    @Query(nativeQuery = true, value = "select di.uid, di.name from device_info di left join security_group__device_info sgdi on sgdi.device_id = di.uid where sgdi.security_group_id =:sgId ")
    List<Object[]> findDevicesBySecurityGroupId(@Param("sgId") String sgId);
    @Query(nativeQuery = true, value = "select c.credId from credentials c left join security_group__credentials sgc on sgc.credentials_id = c.credId where sgc.security_group_id =:sgId ")
    List<String> findCredentialsForSecurityGroup(@Param("sgId") String sgId);
    @Query(nativeQuery = true, value = "select c.credId from credentials c left join credentials__device_info__security_group sgc on sgc.credId = c.credId where sgc.sgid =:sgId ")
    List<String> findCredentialsForSecurityGroup2(@Param("sgId") String sgId);
    @Modifying
    @Query(nativeQuery = true, value = "INSERT INTO security_group__device_info (security_group_id, device_id) VALUES(:sgId, :deviceId) ")
    void insertMappingOfSecurityGroupAndDevices(@Param("sgId") String sgId, @Param("deviceId") String deviceId);

    @Modifying
    @Query(nativeQuery = true, value = "delete from security_group__device_info where security_group_id=:sgId")
    void removeMappingOfSecurityGroupAndDevices(@Param("sgId") String sgId);
    @Modifying
    @Query(nativeQuery = true, value = "delete from credentials__device_info__security_group where sgId=:sgId")
    void removeMappingOfCredentialsAndDevices2(@Param("sgId") String sgId);
    @Modifying
    @Query(nativeQuery = true, value = "INSERT INTO security_group__credentials (security_group_id, credentials_id) VALUES(:sgId, :credId)")
    void insertSecurityGroupAndCredentials(@Param("sgId") String sgId, @Param("credId") String credId);
    @Modifying
    @Query(nativeQuery = true, value = "update security_group__credentials set credentials_id = :credId where security_group_id=:sgId")
    void updateSecurityGroupAndCredentials(@Param("sgId") String sgId, @Param("credId") String credId);
}
