package org.store.bankcore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateAccountRequest(

        @NotBlank(message = "Account type is required")
        @Pattern(
                regexp = "SAVINGS|CHECKING",
                message = "Account type must be SAVINGS or CHECKING"
        )
        String accountType

) {
}