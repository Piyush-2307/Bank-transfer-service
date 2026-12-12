package com.banking.transaction.dto.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(

        @NotBlank
        @Size(max = 150)
        String ownerName,

        @Email
        @NotBlank
        String email
) {}
