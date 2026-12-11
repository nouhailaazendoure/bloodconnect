package com.bloodconnect.repository;

import com.bloodconnect.model.BloodCenter;
import com.bloodconnect.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BloodCenterRepository extends JpaRepository<BloodCenter, Long> {

    Optional<BloodCenter> findByOwner(User owner);

    List<BloodCenter> findByApprovedTrueOrderByCityAscNameAsc();

    List<BloodCenter> findByApprovedTrueAndCityContainingIgnoreCaseOrderByNameAsc(String city);

    long countByApproved(boolean approved);
}
