package com.healthdekho.service;

import com.healthdekho.dto.LoginRequest;
import com.healthdekho.dto.LoginResponse;
import com.healthdekho.entity.Customer;
import com.healthdekho.repository.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class AuthService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest) {
        log.info("Attempting login for email: {}", loginRequest.getEmail());

        Customer customer = customerRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> {
                    log.error("Customer not found with email: {}", loginRequest.getEmail());
                    return new RuntimeException("Invalid email or password");
                });

        if (!passwordEncoder.matches(loginRequest.getPassword(), customer.getPassword())) {
            log.error("Password mismatch for customer: {}", loginRequest.getEmail());
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(customer.getEmail());

        log.info("Login successful for customer: {}", loginRequest.getEmail());

        return LoginResponse.builder()
                .token(token)
                .customerId(customer.getCustomerId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .build();
    }

    public void logout() {
        log.info("Customer logged out");
    }
}
