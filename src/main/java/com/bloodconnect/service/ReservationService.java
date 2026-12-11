package com.bloodconnect.service;

import com.bloodconnect.exception.ResourceNotFoundException;
import com.bloodconnect.model.Campaign;
import com.bloodconnect.model.Reservation;
import com.bloodconnect.model.ReservationStatus;
import com.bloodconnect.model.User;
import com.bloodconnect.repository.CampaignRepository;
import com.bloodconnect.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CampaignRepository campaignRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              CampaignRepository campaignRepository) {
        this.reservationRepository = reservationRepository;
        this.campaignRepository = campaignRepository;
    }

    @Transactional
    public void reserve(User donor, Long campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campagne introuvable"));

        if (!campaign.isActive() || !campaign.getCenter().isApproved()) {
            throw new IllegalStateException("Cette campagne n'est pas disponible.");
        }
        if (campaign.isPast()) {
            throw new IllegalStateException("Cette campagne est déjà terminée.");
        }

        Optional<Reservation> existing = reservationRepository.findByDonorAndCampaign(donor, campaign);
        if (existing.isPresent() && existing.get().getStatus() == ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Vous êtes déjà inscrit(e) à cette campagne.");
        }
        if (campaign.isFull()) {
            throw new IllegalStateException("Il n'y a plus de places disponibles.");
        }

        Reservation reservation = existing.orElseGet(Reservation::new);
        reservation.setDonor(donor);
        reservation.setCampaign(campaign);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCreatedAt(LocalDateTime.now());
        reservationRepository.save(reservation);
    }

    @Transactional
    public void cancel(User donor, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable"));

        if (!reservation.getDonor().getId().equals(donor.getId())) {
            throw new IllegalStateException("Cette réservation ne vous appartient pas.");
        }
        if (reservation.getCampaign().isPast()) {
            throw new IllegalStateException("Impossible d'annuler une campagne déjà terminée.");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public List<Reservation> findByDonor(User donor) {
        return reservationRepository.findByDonorOrderByCreatedAtDesc(donor);
    }

    public List<Reservation> findByCampaign(Campaign campaign) {
        return reservationRepository.findByCampaignOrderByCreatedAtAsc(campaign);
    }

    public Optional<Reservation> findByDonorAndCampaign(User donor, Campaign campaign) {
        return reservationRepository.findByDonorAndCampaign(donor, campaign);
    }

    public long countConfirmed() {
        return reservationRepository.countByStatus(ReservationStatus.CONFIRMED);
    }
}
