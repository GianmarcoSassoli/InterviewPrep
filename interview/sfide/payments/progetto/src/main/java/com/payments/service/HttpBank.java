package com.payments.service;

import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/** Talks to the server of the bank. */
@Component
class HttpBank implements Bank {

    private final RestClient bank;

    HttpBank(@Value("${payments.bank-url:http://localhost:9091}") String url) {
        this.bank = RestClient.create(url);
    }

    @Override
    public Answer charge(String reference, String card, int cents) {
        try {
            return bank.post()
                    .uri("/charges")
                    .body(Map.of("reference", reference, "card", card, "cents", cents))
                    .retrieve()
                    .body(Answer.class);
        } catch (ResourceAccessException e) {
            throw new BankSilentException();
        }
    }

    @Override
    public Optional<Answer> answerTo(String reference) {
        return Optional.ofNullable(
                bank.get().uri("/charges/{reference}", reference).retrieve().body(Answer.class));
    }

    @Override
    public void refund(String reference, int cents) {
        bank.post()
                .uri("/charges/{reference}/refunds", reference)
                .body(Map.of("cents", cents))
                .retrieve()
                .toBodilessEntity();
    }
}
