package com.payments.controller;

import com.payments.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhook")
public class WebhookController
{
    private static final Logger LOG = LoggerFactory.getLogger(WebhookController.class);

    private final PaymentService service;
    public WebhookController(PaymentService service)
    {
        this.service = service;
    }

    @PostMapping("/razorpay")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload,@RequestHeader("X-Razorpay-Signature") String signature)
    {
        int startTimeMillis = (int) System.currentTimeMillis();
        try
        {
            LOG.info("API CALL STARTED ::/api/webhook/razorpay:: Received webhook with payload: {}", payload);
            service.verifyPaymentUsingWebhook(payload,signature);
            LOG.info("API CALL ENDED ::/api/webhook/razorpay:: perfLog :{} ms", System.currentTimeMillis() - startTimeMillis);
            return ResponseEntity.status(HttpStatus.OK).build();
        }
        catch (Exception e)
        {
            LOG.error("Error in /api/webhook/razorpay :: {}", e.getMessage(),e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
