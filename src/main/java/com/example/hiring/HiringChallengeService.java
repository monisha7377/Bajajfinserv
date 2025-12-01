package com.example.hiring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.hiring.dto.FinalQueryRequest;
import com.example.hiring.dto.GenerateWebhookRequest;
import com.example.hiring.dto.GenerateWebhookResponse;
import com.example.hiring.sql.SqlSolution;

@Service
public class HiringChallengeService {

    private static final Logger log = LoggerFactory.getLogger(HiringChallengeService.class);

    private final RestTemplate restTemplate;
    private final HiringProperties properties;

    public HiringChallengeService(RestTemplate restTemplate, HiringProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public void runChallenge() {
        try {
            log.info("Starting hiring challenge flow...");

            // 1. Call generateWebhook
            String generateUrl = properties.getBaseUrl() + "/generateWebhook/JAVA";

            GenerateWebhookRequest requestBody = new GenerateWebhookRequest(
                    properties.getName(),
                    properties.getRegNo(),
                    properties.getEmail()
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<GenerateWebhookRequest> entity =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<GenerateWebhookResponse> response =
                    restTemplate.exchange(
                            generateUrl,
                            HttpMethod.POST,
                            entity,
                            GenerateWebhookResponse.class
                    );

            GenerateWebhookResponse body = response.getBody();
            if (body == null || body.getWebhook() == null || body.getAccessToken() == null) {
                log.error("Invalid response from generateWebhook endpoint: {}", body);
                return;
            }

            String webhookUrl = body.getWebhook();
            String accessToken = body.getAccessToken();

            log.info("Received webhook URL: {}", webhookUrl);
            log.info("Received access token: {}", accessToken);

            // 2. SQL query
            String finalQuery = SqlSolution.FINAL_QUERY;
            log.info("Prepared final SQL query to submit.");

            // 3. Submit finalQuery to webhook
            FinalQueryRequest finalQueryRequest = new FinalQueryRequest(finalQuery);

            HttpHeaders submitHeaders = new HttpHeaders();
            submitHeaders.setContentType(MediaType.APPLICATION_JSON);
            // as per assignment: Authorization: <accessToken>
            submitHeaders.set("Authorization", accessToken);

            HttpEntity<FinalQueryRequest> submitEntity =
                    new HttpEntity<>(finalQueryRequest, submitHeaders);

            ResponseEntity<String> submitResponse =
                    restTemplate.exchange(
                            webhookUrl,
                            HttpMethod.POST,
                            submitEntity,
                            String.class
                    );

            log.info("Submit response status: {}", submitResponse.getStatusCode());
            log.info("Submit response body  : {}", submitResponse.getBody());

        } catch (Exception ex) {
            log.error("Error while running hiring challenge flow", ex);
        }
    }
}
