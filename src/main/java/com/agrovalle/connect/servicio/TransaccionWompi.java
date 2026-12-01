package com.agrovalle.connect.servicio;

public record TransaccionWompi(
        String id,
        String status,
        String reference,
        long amountInCents,
        String currency) {
}
