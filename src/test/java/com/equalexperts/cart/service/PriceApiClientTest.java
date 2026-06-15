package com.equalexperts.cart.service;

import com.equalexperts.cart.exception.ProductRetrievalException;
import com.equalexperts.cart.model.Product;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PriceApiClientTest {

    @Mock
    private HttpClient httpClient;
    private PriceApiClient priceApiClient;
    @Mock
    private HttpResponse<String> response;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        priceApiClient = new PriceApiClient(httpClient, objectMapper);
    }

    // -------------------------
    // POSITIVE CASES
    // -------------------------

    @Test
    void shouldReturnProductSuccessfully() throws Exception {

        String json = """
        {
          "title": "cornflakes",
          "price": 2.52
        }
        """;

        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);

        when(httpClient.send(
                any(HttpRequest.class),
                ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()
        )).thenReturn(response);

        Product product = priceApiClient.getProduct("cornflakes");

        assertEquals("cornflakes", product.getProductName());
        assertEquals(new BigDecimal("2.52"), product.getPrice());
    }

    // -------------------------
    // NEGATIVE TESTS
    // -------------------------

    @Test
    void shouldThrowExceptionWhenResponseIsNot200() throws Exception {

        when(response.statusCode()).thenReturn(404);

        when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(response);

        assertThrows(ProductRetrievalException.class,
                () -> priceApiClient.getProduct("cornflakes"));
    }

    @Test
    void shouldThrowExceptionWhenHttpFails() throws Exception {

        when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenThrow(new RuntimeException("Network failure"));

        assertThrows(ProductRetrievalException.class,
                () -> priceApiClient.getProduct("cornflakes"));
    }

    @Test
    void shouldThrowExceptionForInvalidJson() throws Exception {

        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn("INVALID_JSON");

        when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(response);

        assertThrows(ProductRetrievalException.class,
                () -> priceApiClient.getProduct("cornflakes"));
    }

    // -------------------------
    // EDGE CASES
    // -------------------------

    @Test
    void shouldFailWhenTitleMissing() throws Exception {

        String json = """
        {
          "price": 2.52
        }
        """;

        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);

        when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(response);

        assertThrows(RuntimeException.class,
                () -> priceApiClient.getProduct("cornflakes"));
    }

    @Test
    void shouldFailWhenPriceMissing() throws Exception {

        String json = """
        {
          "title": "cornflakes"
        }
        """;

        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);

        when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(response);

        assertThrows(RuntimeException.class,
                () -> priceApiClient.getProduct("cornflakes"));
    }

    @Test
    void shouldThrowExceptionForEmptyResponse() throws Exception {

        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn("");

        when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(response);

        assertThrows(ProductRetrievalException.class,
                () -> priceApiClient.getProduct("cornflakes"));
    }
}
