package com.trafficinspector.customer;

import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class CustomerService {
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    CustomerService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    CustomerResponse signUp(CreateCustomerRequest request) {
        String passwordHash = passwordEncoder.encode(request.password());
        try {
            return this.customerRepository.save(request.name(),request.email().toLowerCase(Locale.ROOT),passwordHash );
        }
        catch( DuplicateKeyException e ){
            throw new EmailAlreadyUsedException();
        }
    }
}
