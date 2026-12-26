package org.store.bankcore.dto;

public record CustomerResponse(

        Long id,
        String customerId,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String status
){

}
