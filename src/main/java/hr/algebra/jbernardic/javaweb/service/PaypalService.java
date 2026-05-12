package hr.algebra.jbernardic.javaweb.service;

import org.springframework.beans.factory.annotation.Value;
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

    public CompletableFuture<String> createOrderAsync(BigDecimal total) {
        var body = """
                {"intent":"CAPTURE","purchase_units":[{"amount":{"currency_code":"EUR","value":"%s"}}]}
                """.formatted(format(total));

        return getAccessTokenAsync().thenCompose(token -> {
            var req = HttpRequest.newBuilder(URI.create(baseUrl + "/v2/checkout/orders"))
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            return http.sendAsync(req, HttpResponse.BodyHandlers.ofString());
        }).thenApply(r -> new ObjectMapper().readTree(r.body()).get("id").asString());
    }

    public CompletableFuture<Boolean> captureOrderAsync(String orderId) {
        return getAccessTokenAsync().thenCompose(token -> {
            var url = "%s/v2/checkout/orders/%s/capture".formatted(baseUrl, orderId);
            var req = HttpRequest.newBuilder(URI.create(url))
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            return http.sendAsync(req, HttpResponse.BodyHandlers.ofString());
        }).thenApply(r -> {
            var status = new ObjectMapper().readTree(r.body()).get("status").asString();
            return "COMPLETED".equals(status);
        });
    }

    private CompletableFuture<String> getAccessTokenAsync() {
        var req = HttpRequest.newBuilder(URI.create(baseUrl + "/v1/oauth2/token"))
                .header("Authorization", "Basic " + Base64.getEncoder()
                        .encodeToString((clientId + ":" + secret).getBytes()))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials"))
                .build();

        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> new ObjectMapper().readTree(r.body()).get("access_token").asString());
    }

    private String format(BigDecimal total) {
        var df = new DecimalFormat();
        df.setMaximumFractionDigits(2);
        df.setMinimumFractionDigits(0);
        df.setGroupingUsed(false);
        return df.format(total);
    }
}
