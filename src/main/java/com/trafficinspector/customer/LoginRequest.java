package com.trafficinspector.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
    @Override
    public String toString() {
        String message = "LoginRequest[email=" + email + ",password=****]";
        return message;
    }
}