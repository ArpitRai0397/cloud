package com.equalexperts.cart.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.equalexperts.cart.exception.ProductRetrievalException;
import com.equalexperts.cart.model.Product;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PriceApiClient {

    private static final String BASE_URL =
            "https://equalexperts.github.io/backend-take-home-test-data/";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public PriceApiClient(HttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    public Product getProduct(String productName) {

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + productName + ".json"))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new ProductRetrievalException(
                        "Product not found: " + productName
                );
            }

            JsonNode json = objectMapper.readTree(response.body());

            return new Product(
                    json.get("title").asText(),
                    json.get("price").decimalValue()
            );

        } catch (Exception e) {
            throw new ProductRetrievalException(
                    "Error fetching product: " + productName,
                    e
            );
        }
    }
}