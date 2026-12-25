package com.internconnect.subscription;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.internconnect.common.ApiException;
import com.internconnect.common.CryptoUtil;
import com.internconnect.config.AppProperties;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Service
public class RazorpayClientService {
    private static final Logger log = LoggerFactory.getLogger(RazorpayClientService.class);
    private final AppProperties props;
    private final ObjectMapper mapper;
    private final HttpClient http = HttpClient.newHttpClient();

    public RazorpayClientService(AppProperties props, ObjectMapper mapper) {
        this.props = props;
        this.mapper = mapper;
    }

    public boolean isConfigured() {
        return !props.getRazorpay().getKeyId().isBlank() && !props.getRazorpay().getKeySecret().isBlank();
    }

    public String getKeyId() {
        return props.getRazorpay().getKeyId();
    }

    /** Test credentials bypass the business-hours restriction; live payments remain restricted. */
    public boolean isTestMode() {
        return "test".equalsIgnoreCase(props.getRazorpay().effectiveMode());
    }

    public String createOrder(int amountPaise, String currency, String receipt) {
        if (!isConfigured()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "RAZORPAY_NOT_CONFIGURED",
                    "Razorpay credentials are not configured on the server. Set RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET.");
        }
        try {
            String auth = Base64.getEncoder().encodeToString(
                    (props.getRazorpay().getKeyId() + ":" + props.getRazorpay().getKeySecret()).getBytes(StandardCharsets.UTF_8));
            String json = mapper.writeValueAsString(Map.of(
                    "amount", amountPaise,
                    "currency", currency,
                    "receipt", receipt
            ));
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/orders"))
                    .header("Authorization", "Basic " + auth)
                    .header("Content-Type", "application/json")
                    .timeout(java.time.Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                String providerCode = "unknown";
                String providerDescription = "";
                try {
                    JsonNode error = mapper.readTree(resp.body()).path("error");
                    providerCode = error.path("code").asText("unknown");
                    providerDescription = error.path("description").asText("");
                } catch (Exception ignored) {
                    // Never log or return an unparseable provider response body.
                }
                log.warn("Razorpay order request rejected: httpStatus={}, providerCode={}, description={}",
                        resp.statusCode(), safeLogValue(providerCode), safeLogValue(providerDescription));
                String message;
                if (resp.statusCode() == 401 || resp.statusCode() == 403) {
                    message = "Razorpay rejected the configured credentials. Check that the Test Mode Key ID and Key Secret are a matching pair.";
                } else if (resp.statusCode() == 400) {
                    message = "Razorpay rejected the order details. Check the provider error in the server logs.";
                } else {
                    message = "Razorpay could not create the order (provider HTTP " + resp.statusCode() + "). Please try again.";
                }
                throw new ApiException(HttpStatus.BAD_GATEWAY, "RAZORPAY_ERROR", message);
            }
            JsonNode node = mapper.readTree(resp.body());
            if (node.path("id").asText("").isBlank()) {
                log.error("Razorpay order response did not contain an order id");
                throw new ApiException(HttpStatus.BAD_GATEWAY, "RAZORPAY_INVALID_RESPONSE",
                        "Razorpay returned an invalid order response. Please try again.");
            }
            return node.path("id").asText();
        } catch (ApiException e) {
            throw e;
        } catch (java.net.http.HttpTimeoutException e) {
            log.warn("Razorpay order request timed out");
            throw new ApiException(HttpStatus.GATEWAY_TIMEOUT, "RAZORPAY_TIMEOUT",
                    "Razorpay did not respond in time. Please try again.");
        } catch (Exception e) {
            log.error("Unable to reach Razorpay API: {}", e.getClass().getSimpleName());
            throw new ApiException(HttpStatus.BAD_GATEWAY, "RAZORPAY_CONNECTION_ERROR",
                    "InternConnect could not connect to Razorpay. Please try again shortly.");
        }
    }

    private String safeLogValue(String value) {
        if (value == null || value.isBlank()) return "";
        String singleLine = value.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ');
        return singleLine.substring(0, Math.min(singleLine.length(), 240));
    }

    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature) {
        if (!isConfigured() || orderId == null || paymentId == null || signature == null) return false;
        String expected = CryptoUtil.hmacSha256Hex(props.getRazorpay().getKeySecret(), orderId + "|" + paymentId);
        return CryptoUtil.constantTimeEquals(expected, signature);
    }

    public boolean verifyCapturedPayment(String paymentId, String expectedOrderId, int expectedAmountPaise, String expectedCurrency) {
        if (!isConfigured() || paymentId == null || paymentId.isBlank()) return false;
        try {
            String auth = Base64.getEncoder().encodeToString(
                    (props.getRazorpay().getKeyId() + ":" + props.getRazorpay().getKeySecret()).getBytes(StandardCharsets.UTF_8));
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/payments/" + paymentId))
                    .header("Authorization", "Basic " + auth)
                    .timeout(java.time.Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) return false;
            JsonNode payment = mapper.readTree(resp.body());
            return "captured".equalsIgnoreCase(payment.path("status").asText())
                    && expectedOrderId.equals(payment.path("order_id").asText())
                    && expectedAmountPaise == payment.path("amount").asInt(-1)
                    && expectedCurrency.equalsIgnoreCase(payment.path("currency").asText());
        } catch (Exception e) {
            return false;
        }
    }

    public boolean verifyWebhookSignature(String rawBody, String signatureHeader) {
        String secret = props.getRazorpay().getWebhookSecret();
        if (secret == null || secret.isBlank() || signatureHeader == null) return false;
        String expected = CryptoUtil.hmacSha256Hex(secret, rawBody);
        return CryptoUtil.constantTimeEquals(expected, signatureHeader);
    }
}