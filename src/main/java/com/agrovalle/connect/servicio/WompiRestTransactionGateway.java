package com.agrovalle.connect.servicio;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class WompiRestTransactionGateway implements WompiTransactionGateway {

    private final RestClient restClient;

    public WompiRestTransactionGateway(
            @Value("${agrovalle.pse.api-base-url:https://sandbox.wompi.co/v1}") String apiBaseUrl) {
        restClient = RestClient.create(apiBaseUrl);
    }

    @Override
    public TransaccionWompi consultar(String transactionId) {
        try {
            ApiResponse respuesta = restClient.get()
                    .uri("/transactions/{transactionId}", transactionId)
                    .retrieve()
                    .body(ApiResponse.class);
            if (respuesta == null || respuesta.data() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Wompi devolvió una respuesta de transacción vacía.");
            }
            return respuesta.data().comoTransaccion();
        } catch (RestClientResponseException error) {
            if (error.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Wompi no encontró esa transacción.", error);
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "No fue posible verificar el pago con Wompi.", error);
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Wompi no está disponible para verificar el pago.", error);
        }
    }

    private record ApiResponse(ApiTransaction data) {
    }

    private record ApiTransaction(
            String id,
            String status,
            String reference,
            @JsonProperty("amount_in_cents") long amountInCents,
            String currency) {

        private TransaccionWompi comoTransaccion() {
            return new TransaccionWompi(id, status, reference, amountInCents, currency);
        }
    }
}
