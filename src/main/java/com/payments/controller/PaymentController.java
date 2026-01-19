package com.payments.controller;

import com.payments.constants.PaymentConstants;
import com.payments.dto.CreateOrderInputDto;
import com.payments.dto.CreateOrderResponseDto;
import com.payments.dto.PaymentVerificationRequest;
import com.payments.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/payment")
public class PaymentController
{
    private final PaymentService service;

    public PaymentController(PaymentService service)
    {
        this.service = service;
    }

    private static final Logger LOG = LoggerFactory.getLogger(PaymentController.class);

    @PostMapping(value = "/createorder")
    public ResponseEntity<Object> createOrder(@RequestBody(required = true) CreateOrderInputDto createOrderInputDto, HttpServletRequest request)
    {
        long startTimeMillis = System.currentTimeMillis();
        LOG.info("API CALL Started /api/payment/createorder");
        Map<String, Object> response;
        try
        {
            CreateOrderResponseDto resp = service.createOrder(createOrderInputDto);
            LOG.info("API CALL Ended /api/payment/createorder:: perfLog :{} ms", System.currentTimeMillis() - startTimeMillis);
            return new ResponseEntity<>(resp, HttpStatus.OK);
        }
        catch (Exception e)
        {
            LOG.error("Error in /api/payment/createorder :: {}", e.getMessage(),e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(PaymentConstants.ERROR, "unable to create order"));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<Object> verifyPayment(@RequestBody PaymentVerificationRequest request)
    {
        long startTimeMillis = System.currentTimeMillis();
        LOG.info("API CALL Started /api/payment/verify");
        try
        {
            Map<String, Object> response = service.verifyPayment(request);
            LOG.info("API CALL Ended /api/payment/verify:: perfLog :{} ms", System.currentTimeMillis() - startTimeMillis);
            return new ResponseEntity(response,HttpStatus.OK);
        }
        catch (Exception e)
        {
            LOG.error("Error in /api/payment/verify :: {}", e.getMessage(),e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("status", "FAILED"));
        }
    }

}
