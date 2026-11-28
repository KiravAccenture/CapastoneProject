package com.healthdekho.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDTO {

    private Long customerId;
    private String customerName;
    private LocalDate dateOfBirth;
    private String email;
    private String phoneNumber;
    private String address;
}
