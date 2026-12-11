package com.bloodconnect.controller;

import com.bloodconnect.dto.ProfileForm;
import com.bloodconnect.model.User;
import com.bloodconnect.service.ReservationService;
import com.bloodconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/donor")
public class DonorController {

    private final UserService userService;
    private final ReservationService reservationService;

    public DonorController(UserService userService, ReservationService reservationService) {
        this.userService = userService;
        this.reservationService = reservationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("user", user);
        model.addAttribute("reservations", reservationService.findByDonor(user));
        return "donor/dashboard";
    }

    @PostMapping("/reserve/{campaignId}")
    public String reserve(@PathVariable Long campaignId, Principal principal,
                          RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(principal.getName());
        try {
            reservationService.reserve(user, campaignId);
            redirectAttributes.addFlashAttribute("successMessage", "Votre place est réservée. Merci !");
            return "redirect:/donor/dashboard";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/campaigns/" + campaignId;
        }
    }

    @PostMapping("/cancel/{reservationId}")
    public String cancel(@PathVariable Long reservationId, Principal principal,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(principal.getName());
        try {
            reservationService.cancel(user, reservationId);
            redirectAttributes.addFlashAttribute("successMessage", "Réservation annulée.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/donor/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setCity(user.getCity());
        form.setPhone(user.getPhone());
        form.setBloodGroup(user.getBloodGroup());
        model.addAttribute("form", form);
        return "donor/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@Valid @ModelAttribute("form") ProfileForm form,
                              BindingResult result, Principal principal,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "donor/profile";
        }
        User user = userService.getByEmail(principal.getName());
        userService.updateProfile(user, form);
        redirectAttributes.addFlashAttribute("successMessage", "Profil mis à jour.");
        return "redirect:/donor/dashboard";
    }
}
