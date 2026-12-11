package com.bloodconnect.config;

import com.bloodconnect.model.BloodCenter;
import com.bloodconnect.model.Campaign;
import com.bloodconnect.model.Role;
import com.bloodconnect.model.User;
import com.bloodconnect.repository.BloodCenterRepository;
import com.bloodconnect.repository.CampaignRepository;
import com.bloodconnect.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BloodCenterRepository centerRepository;
    private final CampaignRepository campaignRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           BloodCenterRepository centerRepository,
                           CampaignRepository campaignRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.centerRepository = centerRepository;
        this.campaignRepository = campaignRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        createUser("Administrateur", "admin@bloodconnect.ma", "admin123", Role.ADMIN, "Agadir");

        User donor = createUser("Donneur Demo", "donor@bloodconnect.ma", "donor123", Role.DONOR, "Agadir");
        donor.setBloodGroup("O+");
        userRepository.save(donor);

        User centerUser = createUser("Responsable Centre", "center@bloodconnect.ma", "center123", Role.CENTER, "Agadir");
        BloodCenter center = new BloodCenter();
        center.setName("Centre de transfusion sanguine d'Agadir");
        center.setCity("Agadir");
        center.setAddress("Centre-ville, Agadir");
        center.setPhone("0600000000");
        center.setDescription("Centre de démonstration pour tester l'application.");
        center.setApproved(true);
        center.setOwner(centerUser);
        centerRepository.save(center);

        createCampaign(center, "Grande collecte de décembre", "Venez nombreux donner votre sang !",
                LocalDate.now().plusDays(7), LocalTime.of(9, 0), LocalTime.of(15, 0),
                "Agadir", "Faculté des Sciences, Agadir", 30);
        createCampaign(center, "Collecte à l'université", "Organisée avec les associations étudiantes.",
                LocalDate.now().plusDays(14), LocalTime.of(10, 0), LocalTime.of(16, 0),
                "Agadir", "Campus universitaire, Agadir", 50);
        createCampaign(center, "Collecte du centre-ville", "Une matinée pour sauver des vies.",
                LocalDate.now().plusDays(21), LocalTime.of(8, 30), LocalTime.of(12, 30),
                "Agadir", "Place centrale, Agadir", 20);

        System.out.println(">>> Données de démonstration créées (voir README pour les comptes).");
    }

    private User createUser(String name, String email, String rawPassword, Role role, String city) {
        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setCity(city);
        return userRepository.save(user);
    }

    private void createCampaign(BloodCenter center, String title, String description,
                                LocalDate date, LocalTime start, LocalTime end,
                                String city, String address, int capacity) {
        Campaign c = new Campaign();
        c.setTitle(title);
        c.setDescription(description);
        c.setDate(date);
        c.setStartTime(start);
        c.setEndTime(end);
        c.setCity(city);
        c.setAddress(address);
        c.setCapacity(capacity);
        c.setCenter(center);
        campaignRepository.save(c);
    }
}
