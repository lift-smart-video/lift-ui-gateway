// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.repository;

import org.none.lift.uigateway.entity.Credentials;
import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CredentialsRepository extends JpaRepository<Credentials, String> {

    @Query(nativeQuery = true, value = "select c.credid, c.userid , c.password, c.active, c.created_date, c.modified_date, di.uid, di.name from credentials c inner join credentials__device_info__security_group cdisg on c.credid = cdisg.credid inner join device_info di on di.uid = cdisg.uid")
    List<Object[]> findAllDeviceCredentials();

    @Query(nativeQuery = true, value = "select di.uid,di.name from device_info di left join device_info__credentials dic on dic.device_id = di.uid where dic.credentials_id = :credId")
    List<Object[]> findDeviceByCredentialsId(@Param("credId") String credId);

    @Query(value = "SELECT COUNT(*) FROM device_info__credentials dic where dic.device_id = :deviceId", nativeQuery = true)
    long existsByDeviceId(String deviceId);

    @Query(value = "SELECT COUNT(*) FROM credentials__device_info__security_group dic where dic.uid = :deviceId and sgId is null", nativeQuery = true)
    long existsByDeviceId2(String deviceId);

    @Modifying
    @Query(nativeQuery = true, value = "insert into device_info__credentials (device_id, credentials_id) values (:deviceId,:credId)")
    void mapDeviceAndCredentials(@Param("deviceId") String deviceId, @Param("credId") String credId);

    @Modifying
    @Query(nativeQuery = true, value = "insert into credentials__device_info__security_group (credId, uid, sgId) values (:credId,:uid,:sgId)")
    void mapDeviceAndCredentialsAndSecurityGroup(@Param("uid") String deviceId, @Param("credId") String credId, @Param("sgId") String sgId);
    @Modifying
    @Query(nativeQuery = true, value = "delete from credentials__device_info__security_group where uid =:uid  and sgId is null")
    void removeDeviceAndCredentialsMapping(@Param("uid") String deviceId);

    @Query(nativeQuery = true, value = "select c.* from credentials__device_info__security_group cds left join credentials c on cds.credId = c.credId where cds.uid = :deviceId  and sgId is null ")
    List<Tuple> findByDeviceId(@Param("deviceId") String deviceId);
    @Query(nativeQuery = true, value = "select c.* from credentials__device_info__security_group cdisg left join credentials c on cdisg.credid = c.credid where cdisg.sgid = :sgId and uid is null ")
    List<Tuple> findBySecurityGroupId(@Param("sgId") String sgId);
}
