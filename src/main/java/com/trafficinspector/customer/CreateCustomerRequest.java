package com.trafficinspector.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record CreateCustomerRequest(@NotBlank String name, @NotBlank @Email String email, @NotBlank @Size(min = 8, max = 72) String password) {
    @Override
    public String toString() {
        String message = "CreateCustomerRequest[name=" + name + ",email=" + email + ",password=****]";
        return message;
    }
}
                           