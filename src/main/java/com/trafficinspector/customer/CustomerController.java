package com.trafficinspector.customer;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import jakarta.validation.Valid;

@RestController
class CustomerController {
    private final CustomerService customerService;

    CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/v1/customers")
    @ResponseStatus(HttpStatus.CREATED)
    CustomerResponse signUpCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        return this.customerService.signUp(request);
    }
}
