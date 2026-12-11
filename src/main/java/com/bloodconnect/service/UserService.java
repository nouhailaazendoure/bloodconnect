package com.bloodconnect.service;

import com.bloodconnect.dto.ProfileForm;
import com.bloodconnect.dto.RegisterForm;
import com.bloodconnect.exception.ResourceNotFoundException;
import com.bloodconnect.model.BloodCenter;
import com.bloodconnect.model.Role;
import com.bloodconnect.model.User;
import com.bloodconnect.repository.BloodCenterRepository;
import com.bloodconnect.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BloodCenterRepository centerRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       BloodCenterRepository centerRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.centerRepository = centerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Cet email est déjà utilisé.");
        }

        Role role = "CENTER".equals(form.getRole()) ? Role.CENTER : Role.DONOR;

        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(role);
        user.setCity(form.getCity().trim());
        user.setPhone(form.getPhone());
        if (role == Role.DONOR) {
            user.setBloodGroup(emptyToNull(form.getBloodGroup()));
        }
        userRepository.save(user);

        if (role == Role.CENTER) {
            BloodCenter center = new BloodCenter();
            center.setName(form.getCenterName().trim());
            center.setCity(form.getCity().trim());
            center.setAddress(form.getCenterAddress());
            center.setPhone(form.getPhone());
            center.setApproved(false);
            center.setOwner(user);
            centerRepository.save(center);
        }
        return user;
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }

    @Transactional
    public void updateProfile(User user, ProfileForm form) {
        user.setFullName(form.getFullName().trim());
        user.setCity(form.getCity().trim());
        user.setPhone(form.getPhone());
        user.setBloodGroup(emptyToNull(form.getBloodGroup()));
        userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public void toggleEnabled(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalStateException("Impossible de désactiver un administrateur.");
        }
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }

    public long countByRole(Role role) {
        return userRepository.countByRole(role);
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
