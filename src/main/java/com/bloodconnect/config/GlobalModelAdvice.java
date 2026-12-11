package com.bloodconnect.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("bloodGroups")
    public List<String> bloodGroups() {
        return List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    }
}
