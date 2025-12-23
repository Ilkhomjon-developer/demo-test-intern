package com.example.demo.service;

import com.example.demo.enums.Currency;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final RestTemplate restTemplate; // RestTemplate bean sifatida inject qilinadi

    private final String url = "https://cbu.uz/uz/arkhiv-kursov-valyut/veb-masteram/?format=json";

    private final ObjectMapper mapper = new ObjectMapper();

    public long getCbuRate(Currency from, Currency to) {
        try {
            // HTTP call
            String response = restTemplate.getForObject(url, String.class);

            // JSON parsing
            JsonNode json = mapper.readTree(response);

            // Faqat USD misol uchun, agar kerak bo‘lsa Currency parametrlari bilan switch qilsa bo‘ladi
            double rate;
            if (to == Currency.UZS && from == Currency.USD) {
                rate = json.get("data").get("USD").asDouble();
            } else if (to == Currency.USD && from == Currency.UZS) {
                rate = 1 / json.get("data").get("USD").asDouble();
            } else {
                rate = 1.0; // bir xil valyuta uchun
            }

            return (long) (rate * 100); // kursni tiyinlarda qaytarish
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch exchange rate", e);
        }
    }
}
