package com.bfhl.qualifier.service;

import com.bfhl.qualifier.model.SolutionRequest;
import com.bfhl.qualifier.model.WebhookRequest;
import com.bfhl.qualifier.model.WebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class QualifierService {

    private static final Logger logger = LoggerFactory.getLogger(QualifierService.class);
    
    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String SUBMIT_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
    
    private final RestTemplate restTemplate;

    public QualifierService() {
        this.restTemplate = new RestTemplate();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("Application started - Beginning qualifier challenge...");
        
        try {
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();
            
            if (webhookResponse == null || webhookResponse.getWebhook() == null) {
                logger.error("Failed to generate webhook - no response received");
                return;
            }
            
            logger.info("Webhook generated successfully");
            logger.info("Webhook URL: {}", webhookResponse.getWebhook());
            
            // Step 2: Get SQL solution based on regNo
            String sqlQuery = getSqlSolution();
            
            // Step 3: Submit solution
            submitSolution(webhookResponse.getAccessToken(), sqlQuery);
            
            logger.info("Challenge completed successfully!");
            
        } catch (Exception e) {
            logger.error("Error during challenge execution: ", e);
        }
    }

    private WebhookResponse generateWebhook() {
        try {
            // Create request body
            WebhookRequest request = new WebhookRequest("Sanjay Sajnani", "22BCE8541", "sanjay.sajnani@example.com");
            
            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
            
            // Send POST request
            logger.info("Sending POST request to generate webhook...");
            ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                GENERATE_WEBHOOK_URL,
                HttpMethod.POST,
                entity,
                WebhookResponse.class
            );
            
            return response.getBody();
            
        } catch (Exception e) {
            logger.error("Error generating webhook: ", e);
            return null;
        }
    }

    private String getSqlSolution() {
        // 22BCE8541 ends in 41 (odd), so we need to solve Question 1
        // Based on the registration number, determine which question to solve
        String regNo = "22BCE8541";
        int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));
        
        logger.info("Registration number: {}, Last two digits: {}", regNo, lastTwoDigits);
        
        if (lastTwoDigits % 2 == 1) {
            logger.info("Last two digits are ODD - Using Question 1 solution");
            return getQuestion1Solution();
        } else {
            logger.info("Last two digits are EVEN - Using Question 2 solution");
            return getQuestion2Solution();
        }
    }

    private String getQuestion1Solution() {
        // Question 1 SQL Solution
        
        String query = "SELECT d.DEPARTMENT_NAME, t.SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE FROM (SELECT p.EMP_ID, SUM(p.AMOUNT) AS SALARY FROM PAYMENTS p WHERE DAY(p.PAYMENT_TIME) <> 1 GROUP BY p.EMP_ID) t JOIN EMPLOYEE e ON t.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID JOIN (SELECT e2.DEPARTMENT, MAX(s.TotalSalary) AS MaxSalary FROM (SELECT p2.EMP_ID, SUM(p2.AMOUNT) AS TotalSalary FROM PAYMENTS p2 WHERE DAY(p2.PAYMENT_TIME) <> 1 GROUP BY p2.EMP_ID) s JOIN EMPLOYEE e2 ON s.EMP_ID = e2.EMP_ID GROUP BY e2.DEPARTMENT) x ON x.DEPARTMENT = e.DEPARTMENT AND x.MaxSalary = t.SALARY";
        
        logger.info("Question 1 SQL Query: {}", query);
        return query;
    }

    private String getQuestion2Solution() {
        // Question 2 SQL Solution
        // This is a placeholder for even registration numbers
        
        String query = "SELECT * FROM table_name WHERE condition = 'value'";
        
        logger.info("Question 2 SQL Query: {}", query);
        return query;
    }

    private void submitSolution(String accessToken, String sqlQuery) {
        try {
            // Create request body
            SolutionRequest request = new SolutionRequest(sqlQuery);
            
            // Set headers with JWT token
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<SolutionRequest> entity = new HttpEntity<>(request, headers);
            
            // Send POST request
            logger.info("Submitting solution to webhook...");
            ResponseEntity<String> response = restTemplate.exchange(
                SUBMIT_WEBHOOK_URL,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            logger.info("Solution submitted successfully!");
            logger.info("Response status: {}", response.getStatusCode());
            logger.info("Response body: {}", response.getBody());
            
        } catch (Exception e) {
            logger.error("Error submitting solution: ", e);
        }
    }
}
