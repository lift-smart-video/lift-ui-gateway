// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.repository;

import org.none.lift.uigateway.entity.PartyContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface PartyContactRepository extends JpaRepository<PartyContact, String> {

    PartyContact findByDetailsIgnoreCaseContaining(String details);

    @Query(nativeQuery = true, value = "select * from party_contact where contactid in (select contactid from party_role__party_contact where partyid in (select partyid from party_role where role = 'TENANCY'))")
    List<PartyContact> fetchAllParties();

    @Query(nativeQuery = true, value = "select prdidnprl.uid from party_role__device_info__device_network__party_role__location prdidnprl inner join party_role__party_contact prpc on prdidnprl.partyid = prpc.partyid inner join party_contact pc on prpc.contactid = pc.contactid where pc.details = :details and prdidnprl.uid is not null")
    List<String> fetchAllocatedDevices(String details);
}
