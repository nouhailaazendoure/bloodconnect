package com.bloodconnect.controller;

import com.bloodconnect.exception.ResourceNotFoundException;
import com.bloodconnect.model.Campaign;
import com.bloodconnect.model.ReservationStatus;
import com.bloodconnect.model.Role;
import com.bloodconnect.model.User;
import com.bloodconnect.service.BloodCenterService;
import com.bloodconnect.service.CampaignService;
import com.bloodconnect.service.ReservationService;
import com.bloodconnect.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class PublicController {

    private final CampaignService campaignService;
    private final BloodCenterService centerService;
    private final ReservationService reservationService;
    private final UserService userService;

    public PublicController(CampaignService campaignService,
                            BloodCenterService centerService,
                            ReservationService reservationService,
                            UserService userService) {
        this.campaignService = campaignService;
        this.centerService = centerService;
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @GetMapping("/campaigns")
    public String campaigns(@RequestParam(required = false) String city, Model model) {
        model.addAttribute("campaigns", campaignService.findUpcoming(city));
        model.addAttribute("city", city);
        return "campaigns";
    }

    @GetMapping("/campaigns/{id}")
    public String campaignDetail(@PathVariable Long id, Principal principal, Model model) {
        Campaign campaign = campaignService.getById(id);

        if (!campaign.isActive() || !campaign.getCenter().isApproved()) {
            throw new ResourceNotFoundException("Campagne introuvable");
        }

        boolean alreadyReserved = false;
        if (principal != null) {
            User user = userService.getByEmail(principal.getName());
            if (user.getRole() == Role.DONOR) {
                alreadyReserved = reservationService.findByDonorAndCampaign(user, campaign)
                        .map(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                        .orElse(false);
            }
        }

        model.addAttribute("campaign", campaign);
        model.addAttribute("alreadyReserved", alreadyReserved);
        return "campaign-detail";
    }

    @GetMapping("/centers")
    public String centers(@RequestParam(required = false) String city, Model model) {
        model.addAttribute("centers", centerService.findApproved(city));
        model.addAttribute("city", city);
        return "centers";
    }
}
