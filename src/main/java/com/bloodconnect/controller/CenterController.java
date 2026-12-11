package com.bloodconnect.controller;

import com.bloodconnect.dto.CampaignForm;
import com.bloodconnect.dto.CenterForm;
import com.bloodconnect.model.BloodCenter;
import com.bloodconnect.model.Campaign;
import com.bloodconnect.model.User;
import com.bloodconnect.service.BloodCenterService;
import com.bloodconnect.service.CampaignService;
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
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/center")
public class CenterController {

    private final UserService userService;
    private final BloodCenterService centerService;
    private final CampaignService campaignService;
    private final ReservationService reservationService;

    public CenterController(UserService userService,
                            BloodCenterService centerService,
                            CampaignService campaignService,
                            ReservationService reservationService) {
        this.userService = userService;
        this.centerService = centerService;
        this.campaignService = campaignService;
        this.reservationService = reservationService;
    }

    private BloodCenter currentCenter(Principal principal) {
        User user = userService.getByEmail(principal.getName());
        return centerService.getByOwner(user);
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        BloodCenter center = currentCenter(principal);
        List<Campaign> campaigns = campaignService.findByCenter(center);

        int totalPlaces = 0;
        int totalReserved = 0;
        for (Campaign c : campaigns) {
            totalPlaces += c.getCapacity();
            totalReserved += c.getReservedCount();
        }
        int fillRate = totalPlaces == 0 ? 0 : (totalReserved * 100) / totalPlaces;

        model.addAttribute("center", center);
        model.addAttribute("campaigns", campaigns);
        model.addAttribute("totalPlaces", totalPlaces);
        model.addAttribute("totalReserved", totalReserved);
        model.addAttribute("fillRate", fillRate);
        return "center/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        BloodCenter center = currentCenter(principal);
        CenterForm form = new CenterForm();
        form.setName(center.getName());
        form.setCity(center.getCity());
        form.setAddress(center.getAddress());
        form.setPhone(center.getPhone());
        form.setDescription(center.getDescription());
        model.addAttribute("form", form);
        return "center/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@Valid @ModelAttribute("form") CenterForm form,
                              BindingResult result, Principal principal,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "center/profile";
        }
        centerService.update(currentCenter(principal), form);
        redirectAttributes.addFlashAttribute("successMessage", "Profil du centre mis à jour.");
        return "redirect:/center/dashboard";
    }

    @GetMapping("/campaigns/new")
    public String newCampaign(Principal principal, Model model, RedirectAttributes redirectAttributes) {
        BloodCenter center = currentCenter(principal);
        if (!center.isApproved()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Votre centre doit être validé par un administrateur avant de publier des campagnes.");
            return "redirect:/center/dashboard";
        }

        CampaignForm form = new CampaignForm();
        form.setCity(center.getCity());
        form.setAddress(center.getAddress());
        form.setCapacity(20);

        model.addAttribute("form", form);
        model.addAttribute("formAction", "/center/campaigns");
        model.addAttribute("pageTitle", "Nouvelle campagne");
        return "center/campaign-form";
    }

    @PostMapping("/campaigns")
    public String createCampaign(@Valid @ModelAttribute("form") CampaignForm form,
                                 BindingResult result, Principal principal, Model model,
                                 RedirectAttributes redirectAttributes) {
        BloodCenter center = currentCenter(principal);
        if (!center.isApproved()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Votre centre doit être validé par un administrateur avant de publier des campagnes.");
            return "redirect:/center/dashboard";
        }

        checkDates(form, result, true);
        if (result.hasErrors()) {
            model.addAttribute("formAction", "/center/campaigns");
            model.addAttribute("pageTitle", "Nouvelle campagne");
            return "center/campaign-form";
        }

        campaignService.create(form, center);
        redirectAttributes.addFlashAttribute("successMessage", "Campagne publiée !");
        return "redirect:/center/dashboard";
    }

    @GetMapping("/campaigns/{id}/edit")
    public String editCampaign(@PathVariable Long id, Principal principal, Model model) {
        Campaign campaign = campaignService.getOwned(id, currentCenter(principal));

        CampaignForm form = new CampaignForm();
        form.setTitle(campaign.getTitle());
        form.setDescription(campaign.getDescription());
        form.setDate(campaign.getDate());
        form.setStartTime(campaign.getStartTime());
        form.setEndTime(campaign.getEndTime());
        form.setCity(campaign.getCity());
        form.setAddress(campaign.getAddress());
        form.setCapacity(campaign.getCapacity());

        model.addAttribute("form", form);
        model.addAttribute("formAction", "/center/campaigns/" + id);
        model.addAttribute("pageTitle", "Modifier la campagne");
        return "center/campaign-form";
    }

    @PostMapping("/campaigns/{id}")
    public String updateCampaign(@PathVariable Long id,
                                 @Valid @ModelAttribute("form") CampaignForm form,
                                 BindingResult result, Principal principal, Model model,
                                 RedirectAttributes redirectAttributes) {
        BloodCenter center = currentCenter(principal);

        checkDates(form, result, false);
        if (result.hasErrors()) {
            model.addAttribute("formAction", "/center/campaigns/" + id);
            model.addAttribute("pageTitle", "Modifier la campagne");
            return "center/campaign-form";
        }

        campaignService.update(id, form, center);
        redirectAttributes.addFlashAttribute("successMessage", "Campagne modifiée.");
        return "redirect:/center/dashboard";
    }

    @PostMapping("/campaigns/{id}/delete")
    public String deleteCampaign(@PathVariable Long id, Principal principal,
                                 RedirectAttributes redirectAttributes) {
        campaignService.delete(id, currentCenter(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Campagne supprimée.");
        return "redirect:/center/dashboard";
    }

    @GetMapping("/campaigns/{id}/reservations")
    public String reservations(@PathVariable Long id, Principal principal, Model model) {
        Campaign campaign = campaignService.getOwned(id, currentCenter(principal));
        model.addAttribute("campaign", campaign);
        model.addAttribute("reservations", reservationService.findByCampaign(campaign));
        return "center/reservations";
    }

    private void checkDates(CampaignForm form, BindingResult result, boolean checkPast) {
        if (checkPast && form.getDate() != null && form.getDate().isBefore(LocalDate.now())) {
            result.rejectValue("date", "past", "La date ne peut pas être dans le passé");
        }
        if (form.getStartTime() != null && form.getEndTime() != null
                && !form.getEndTime().isAfter(form.getStartTime())) {
            result.rejectValue("endTime", "order", "L'heure de fin doit être après l'heure de début");
        }
    }
}
