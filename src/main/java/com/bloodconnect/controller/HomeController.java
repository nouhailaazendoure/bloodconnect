package com.bloodconnect.controller;

import com.bloodconnect.model.Campaign;
import com.bloodconnect.model.Role;
import com.bloodconnect.service.BloodCenterService;
import com.bloodconnect.service.CampaignService;
import com.bloodconnect.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final CampaignService campaignService;
    private final BloodCenterService centerService;
    private final UserService userService;

    public HomeController(CampaignService campaignService,
                          BloodCenterService centerService,
                          UserService userService) {
        this.campaignService = campaignService;
        this.centerService = centerService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Campaign> upcoming = campaignService.findUpcoming(null);
        List<Campaign> firstOnes = upcoming.size() > 3 ? upcoming.subList(0, 3) : upcoming;

        model.addAttribute("campaigns", firstOnes);
        model.addAttribute("campaignCount", upcoming.size());
        model.addAttribute("centerCount", centerService.countApproved(true));
        model.addAttribute("donorCount", userService.countByRole(Role.DONOR));
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isCenter = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CENTER"));

        if (isAdmin) {
            return "redirect:/admin/dashboard";
        }
        if (isCenter) {
            return "redirect:/center/dashboard";
        }
        return "redirect:/donor/dashboard";
    }
}
