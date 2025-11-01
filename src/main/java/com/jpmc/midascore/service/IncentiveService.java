package com.jpmc.midascore.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import com.jpmc.midascore.foundation.Transaction;
import java.math.BigDecimal;

@Service
public class IncentiveService {

    private final RestTemplate restTemplate;

    public IncentiveService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public BigDecimal getIncentive(Transaction transaction) {
        String url = "http://localhost:8080/incentive";

        try {
            ResponseEntity<IncentiveResponse> response =
                    restTemplate.postForEntity(url, transaction, IncentiveResponse.class);

            if (response.getBody() != null && response.getBody().getAmount() != null) {
                return response.getBody().getAmount();
            }
        } catch (Exception e) {
            System.err.println("⚠️ Incentive API failed: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    // DTO matching the Incentive API's JSON response
    public static class IncentiveResponse {
        private BigDecimal amount;
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }
}
