package com.bloodconnect.dto;

import jakarta.validation.constraints.NotBlank;

public class ProfileForm {

    @NotBlank(message = "Le nom est obligatoire")
    private String fullName;

    @NotBlank(message = "La ville est obligatoire")
    private String city;

    private String phone;
    private String bloodGroup;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
}
