package com.bloodconnect.controller;

import com.bloodconnect.model.Role;
import com.bloodconnect.service.BloodCenterService;
import com.bloodconnect.service.CampaignService;
import com.bloodconnect.service.ReservationService;
import com.bloodconnect.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final BloodCenterService centerService;
    private final CampaignService campaignService;
    private final ReservationService reservationService;

    public AdminController(UserService userService,
                           BloodCenterService centerService,
                           CampaignService campaignService,
                           ReservationService reservationService) {
        this.userService = userService;
        this.centerService = centerService;
        this.campaignService = campaignService;
        this.reservationService = reservationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("donorCount", userService.countByRole(Role.DONOR));
        model.addAttribute("approvedCenters", centerService.countApproved(true));
        model.addAttribute("pendingCenters", centerService.countApproved(false));
        model.addAttribute("campaignCount", campaignService.countAll());
        model.addAttribute("reservationCount", reservationService.countConfirmed());
        return "admin/dashboard";
    }

    @GetMapping("/centers")
    public String centers(Model model) {
        model.addAttribute("centers", centerService.findAll());
        return "admin/centers";
    }

    @PostMapping("/centers/{id}/toggle")
    public String toggleCenter(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        centerService.toggleApproved(id);
        redirectAttributes.addFlashAttribute("successMessage", "Statut du centre mis à jour.");
        return "redirect:/admin/centers";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleEnabled(id);
            redirectAttributes.addFlashAttribute("successMessage", "Compte mis à jour.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/campaigns")
    public String campaigns(Model model) {
        model.addAttribute("campaigns", campaignService.findAll());
        return "admin/campaigns";
    }

    @PostMapping("/campaigns/{id}/toggle")
    public String toggleCampaign(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        campaignService.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Campagne mise à jour.");
        return "redirect:/admin/campaigns";
    }

    @PostMapping("/campaigns/{id}/delete")
    public String deleteCampaign(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        campaignService.deleteByAdmin(id);
        redirectAttributes.addFlashAttribute("successMessage", "Campagne supprimée.");
        return "redirect:/admin/campaigns";
    }
}
