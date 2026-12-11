package com.bloodconnect.controller;

import com.bloodconnect.dto.RegisterForm;
import com.bloodconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {

        if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Les mots de passe ne correspondent pas");
        }

        if ("CENTER".equals(form.getRole())) {
            if (form.getCenterName() == null || form.getCenterName().isBlank()) {
                result.rejectValue("centerName", "required", "Le nom du centre est obligatoire");
            }
            if (form.getCenterAddress() == null || form.getCenterAddress().isBlank()) {
                result.rejectValue("centerAddress", "required", "L'adresse du centre est obligatoire");
            }
        }

        if (!result.hasErrors()) {
            try {
                userService.register(form);
            } catch (IllegalArgumentException e) {
                result.rejectValue("email", "exists", e.getMessage());
            }
        }

        if (result.hasErrors()) {
            return "register";
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Compte créé avec succès ! Vous pouvez vous connecter.");
        return "redirect:/login";
    }
}
