package com.bloodconnect.service;

import com.bloodconnect.dto.CenterForm;
import com.bloodconnect.exception.ResourceNotFoundException;
import com.bloodconnect.model.BloodCenter;
import com.bloodconnect.model.User;
import com.bloodconnect.repository.BloodCenterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BloodCenterService {

    private final BloodCenterRepository centerRepository;

    public BloodCenterService(BloodCenterRepository centerRepository) {
        this.centerRepository = centerRepository;
    }

    public BloodCenter getByOwner(User owner) {
        return centerRepository.findByOwner(owner)
                .orElseThrow(() -> new ResourceNotFoundException("Centre introuvable"));
    }

    public List<BloodCenter> findApproved(String city) {
        if (city == null || city.isBlank()) {
            return centerRepository.findByApprovedTrueOrderByCityAscNameAsc();
        }
        return centerRepository.findByApprovedTrueAndCityContainingIgnoreCaseOrderByNameAsc(city.trim());
    }

    public List<BloodCenter> findAll() {
        return centerRepository.findAll();
    }

    @Transactional
    public void update(BloodCenter center, CenterForm form) {
        center.setName(form.getName().trim());
        center.setCity(form.getCity().trim());
        center.setAddress(form.getAddress().trim());
        center.setPhone(form.getPhone());
        center.setDescription(form.getDescription());
        centerRepository.save(center);
    }

    @Transactional
    public void toggleApproved(Long id) {
        BloodCenter center = centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Centre introuvable"));
        center.setApproved(!center.isApproved());
        centerRepository.save(center);
    }

    public long countApproved(boolean approved) {
        return centerRepository.countByApproved(approved);
    }
}
