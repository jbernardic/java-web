package hr.algebra.jbernardic.javaweb.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.DecimalFormat;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;

@Service
public class PaypalService {

    @Value("${paypal.client-id}")
    private String clientId;

    @Value("${paypal.secret}")
    private String secret;

    @Value("${paypal.base-url}")
    private String baseUrl;

    private final HttpClient http = HttpClient.newHttpClient();

    @Async
    public CompletableFuture<String> createOrderAsync(BigDecimal total) {
        try {
            var body = """
                    {"intent":"CAPTURE","purchase_units":[{"amount":{"currency_code":"EUR","value":"%s"}}]}
                    """.formatted(format(total));

            var token = getAccessToken();
            var req = HttpRequest.newBuilder(URI.create(baseUrl + "/v2/checkout/orders"))
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            var response = http.send(req, HttpResponse.BodyHandlers.ofString());
            var id = new ObjectMapper().readTree(response.body()).get("id").asString();
            return CompletableFuture.completedFuture(id);
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    @Async
    public CompletableFuture<Boolean> captureOrderAsync(String orderId) {
        try {
            var token = getAccessToken();
            var url = "%s/v2/checkout/orders/%s/capture".formatted(baseUrl, orderId);
            var req = HttpRequest.newBuilder(URI.create(url))
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            var response = http.send(req, HttpResponse.BodyHandlers.ofString());
            var status = new ObjectMapper().readTree(response.body()).get("status").asString();
            return CompletableFuture.completedFuture("COMPLETED".equals(status));
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    private String getAccessToken() throws Exception {
        var req = HttpRequest.newBuilder(URI.create(baseUrl + "/v1/oauth2/token"))
                .header("Authorization", "Basic " + Base64.getEncoder()
                        .encodeToString((clientId + ":" + secret).getBytes()))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials"))
                .build();

        var response = http.send(req, HttpResponse.BodyHandlers.ofString());
        return new ObjectMapper().readTree(response.body()).get("access_token").asString();
    }

    private String format(BigDecimal total) {
        var df = new DecimalFormat();
        df.setMaximumFractionDigits(2);
        df.setMinimumFractionDigits(0);
        df.setGroupingUsed(false);
        return df.format(total);
    }
}
