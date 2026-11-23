// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.repository;

import org.none.lift.uigateway.entity.PartyRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import sensoraas_api.api.DeviceInfo;

import java.util.List;

public interface PartyRoleRepository extends JpaRepository<PartyRole, String> {

    PartyRole findByName(String name);

    @Query(nativeQuery = true, value = "select pr.role, pr.name, a.hash, a.clear from party_contact pc inner join party_role__party_contact prpc on prpc.contactid = pc.contactid inner join party_role pr on pr.partyid = prpc.partyid inner join party_contact__authourities pca on pca.contactid = pc.contactid inner join authourities a on a.authid = pca.authid where pc.details ilike (:username) and pr.name = :roleName and pc.status = 'active'")
    Object validateUser(String username, String roleName);


    @Query("select pr from PartyRole pr where pr.partyid in (select partyid from PartyRolePartyContact where contactid in (select contactid from PartyContact where details ilike (:username)))")
    List<PartyRole> fetchAllRolesForLoggedInUser(String username);

    //@Query(value = "", nativeQuery = true)
    //Object[] validateUser(@Param("username") String username, @Param("roleName") String roleName);

//    @Query(nativeQuery = true, value = "select pr.role, pr.name, pc.contactid, pc.details, p.name, dn.network_id, di.name from party_role pr inner join party_role__party_contact prpc on pr.partyid = prpc.partyid inner join party_contact pc on prpc.contactid = pc.contactid left join party_role__privileges prp on prp.partyid = pr.partyid left join privileges p on p.privid = prp.privid left join party_role__device_info__device_network__location prdidn on prdidn.partyid = pr.partyid left join device_info di on prdidn.uid = di.uid left join device_network dn on prdidn.netid = dn.netid")
//    List<Object[]> fetchAllUsers();

    @Query(nativeQuery = true, value = "select pr.name, p.name from party_contact pc inner join party_role__party_contact prpc on prpc.contactid = pc.contactid inner join party_role pr on pr.partyid = prpc.partyid inner join party_role__privileges prp on pr.partyid = prp.partyid inner join privileges p on p.privid = prp.privid where pc.details = :details")
    List<Object[]> fetchDetailedUserDetails(String details);

    @Query(nativeQuery = true, value = "select count(distinct uid) from party_role__device_info__device_network__party_role__location where partyid in (select partyid from party_role where name = :rolename)")
    Integer getDeviceCount(String rolename);

    @Query(nativeQuery = true, value = "select count(distinct netid) from party_role__device_info__device_network__party_role__location where partyid in (select partyid from party_role where name = :rolename)")
    Integer getNetworkCount(String rolename);

    @Query(nativeQuery = true, value = "select count(*) from party_contact")
    Integer getUserCount(String rolename);

    @Query(nativeQuery = true, value = "select pr.partyid , pr.name , prdidnprl.uid , di.name , prdidnprl.netid, dn.network_id  from party_role__device_info__device_network__party_role__location prdidnprl inner join party_role__party_contact prpc on prdidnprl.partyid = prpc.partyid left join device_info di on prdidnprl.uid = di.uid  left join device_network dn on prdidnprl.netid = dn.netid inner join party_role pr on pr.partyid = prpc.partyid inner join party_contact pc on prpc.contactid = pc.contactid where pc.details = :details")
    List<Object[]> fetchNetworkDeviceMapping(String details);

    @Query(nativeQuery = true, value = "select di.uid, di.name, di.manufacturer, di.model, di.serial_number from device_info di inner join device_info__device_network didn on didn.uid = di.uid inner join party_role__device_info__device_network__party_role__location prdidnprl ON prdidnprl.uid = di.uid inner join party_role pr on pr.partyid = prdidnprl.partyid where didn.netid = :networkId and pr.name = :roleName")
    List<Object[]> getNetworkDevices(String networkId, String roleName);
}
