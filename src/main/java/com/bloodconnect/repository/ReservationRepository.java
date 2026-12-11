package com.bloodconnect.repository;

import com.bloodconnect.model.Campaign;
import com.bloodconnect.model.Reservation;
import com.bloodconnect.model.ReservationStatus;
import com.bloodconnect.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDonorOrderByCreatedAtDesc(User donor);

    List<Reservation> findByCampaignOrderByCreatedAtAsc(Campaign campaign);

    Optional<Reservation> findByDonorAndCampaign(User donor, Campaign campaign);

    long countByStatus(ReservationStatus status);
}
