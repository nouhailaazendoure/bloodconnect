package com.bloodconnect.service;

import com.bloodconnect.dto.CampaignForm;
import com.bloodconnect.exception.ResourceNotFoundException;
import com.bloodconnect.model.BloodCenter;
import com.bloodconnect.model.Campaign;
import com.bloodconnect.repository.CampaignRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;

    public CampaignService(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    public List<Campaign> findUpcoming(String city) {
        if (city == null || city.isBlank()) {
            return campaignRepository.findUpcoming(LocalDate.now());
        }
        String pattern = "%" + city.trim().toLowerCase() + "%";
        return campaignRepository.findUpcomingByCity(LocalDate.now(), pattern);
    }

    public Campaign getById(Long id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campagne introuvable"));
    }

    public Campaign getOwned(Long id, BloodCenter center) {
        Campaign campaign = getById(id);
        if (!campaign.getCenter().getId().equals(center.getId())) {
            throw new AccessDeniedException("Cette campagne n'appartient pas à votre centre.");
        }
        return campaign;
    }

    public List<Campaign> findByCenter(BloodCenter center) {
        return campaignRepository.findByCenterOrderByDateAscStartTimeAsc(center);
    }

    public List<Campaign> findAll() {
        return campaignRepository.findAllByOrderByDateDesc();
    }

    @Transactional
    public Campaign create(CampaignForm form, BloodCenter center) {
        Campaign campaign = new Campaign();
        copyFields(form, campaign);
        campaign.setCenter(center);
        return campaignRepository.save(campaign);
    }

    @Transactional
    public void update(Long id, CampaignForm form, BloodCenter center) {
        Campaign campaign = getOwned(id, center);
        copyFields(form, campaign);
        campaignRepository.save(campaign);
    }

    @Transactional
    public void delete(Long id, BloodCenter center) {
        Campaign campaign = getOwned(id, center);
        campaignRepository.delete(campaign);
    }

    @Transactional
    public void toggleActive(Long id) {
        Campaign campaign = getById(id);
        campaign.setActive(!campaign.isActive());
        campaignRepository.save(campaign);
    }

    @Transactional
    public void deleteByAdmin(Long id) {
        campaignRepository.delete(getById(id));
    }

    public long countAll() {
        return campaignRepository.count();
    }

    private void copyFields(CampaignForm form, Campaign campaign) {
        campaign.setTitle(form.getTitle().trim());
        campaign.setDescription(form.getDescription());
        campaign.setDate(form.getDate());
        campaign.setStartTime(form.getStartTime());
        campaign.setEndTime(form.getEndTime());
        campaign.setCity(form.getCity().trim());
        campaign.setAddress(form.getAddress().trim());
        campaign.setCapacity(form.getCapacity());
    }
}
