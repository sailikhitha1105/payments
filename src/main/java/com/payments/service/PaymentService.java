package com.payments.service;

import com.payments.dto.CreateOrderInputDto;
import com.payments.dto.CreateOrderResponseDto;
import com.payments.dto.PaymentVerificationRequest;
import com.payments.entity.PaymentDetails;
import com.payments.enums.PaymentStatus;
import com.payments.repository.PaymentDetailsRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class PaymentService
{
    @Value("${razorpay.key}")
    private String keyId;

    @Value("${razorpay.secret}")
    private String secret;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    private static final Logger LOG = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentDetailsRepository paymentDetailsRepo;

    public PaymentService(PaymentDetailsRepository paymentDetailsRepo) {
        this.paymentDetailsRepo = paymentDetailsRepo;
    }

    public CreateOrderResponseDto createOrder(CreateOrderInputDto createOrderInputDto) throws RazorpayException
    {
        LOG.info("Creating order for amount: {},with name: {}, email: {}, mobile: {}", createOrderInputDto.getAmount(), createOrderInputDto.getName(), createOrderInputDto.getEmail(), createOrderInputDto.getMobileNumber());
        RazorpayClient razorpayClient = new RazorpayClient(keyId, secret);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", createOrderInputDto.getAmount() * 100);
        orderRequest.put("currency", "INR");

        Order order = razorpayClient.orders.create(orderRequest);
        String orderId = order.get("id");
        PaymentDetails paymentDetails = new PaymentDetails();
        paymentDetails.setPaymentStatus(PaymentStatus.PAYMENT_INITIATED.displayCode);
        paymentDetails.setAmount(createOrderInputDto.getAmount());
        paymentDetails.setEmail(createOrderInputDto.getEmail());
        paymentDetails.setMobileNumber(createOrderInputDto.getMobileNumber());
        paymentDetails.setCreatedDate(LocalDateTime.now());
        paymentDetails.setOrderId(orderId);

        CreateOrderResponseDto response = new CreateOrderResponseDto();
        response.setOrderId(orderId);
        response.setRazorpayKey(keyId);
        response.setAmount(createOrderInputDto.getAmount());
        response.setCurrency("INR");
        response.setName(createOrderInputDto.getName());
        response.setEmail(createOrderInputDto.getEmail());
        response.setMobile(createOrderInputDto.getMobileNumber());

        paymentDetails.setPaymentStatus(PaymentStatus.PAYMENT_PENDING.displayCode);
        paymentDetailsRepo.save(paymentDetails);
        LOG.info("Created order with orderId: {}", orderId);
        return response;
    }

    public Map<String, Object> verifyPayment(PaymentVerificationRequest request) throws RazorpayException
    {
        JSONObject options = new JSONObject();
        options.put("razorpay_payment_id", request.getRazorpayPaymentId());
        options.put("razorpay_order_id", request.getRazorpayOrderId());
        options.put("razorpay_signature", request.getRazorpaySignature());

        PaymentDetails paymentDetails = paymentDetailsRepo.findByOrderId(request.getRazorpayOrderId());
        if (paymentDetails == null)
        {
            return Map.of("status", "ORDER_NOT_FOUND");
        }
        boolean isValid = Utils.verifyPaymentSignature(options,secret);
        if (isValid)
        {
            paymentDetails.setPaymentStatus(PaymentStatus.PAYMENT_SUCCESS.displayCode);
            paymentDetailsRepo.save(paymentDetails);
            LOG.info("Payment verified successfully for orderId: {}", request.getRazorpayOrderId());
            return Map.of("status", "SUCCESS");
        }
        paymentDetails.setPaymentStatus(PaymentStatus.PAYMENT_FAILED.displayCode);
        paymentDetailsRepo.save(paymentDetails);
        LOG.error("Payment verification failed for orderId: {}", request.getRazorpayOrderId());
        return Map.of("status", "SIGNATURE_INVALID");
    }

    public void verifyPaymentUsingWebhook(String payload, String signature) throws RazorpayException
    {
        boolean isValid = Utils.verifyWebhookSignature(payload, signature, webhookSecret);
        if (!isValid)
        {
            LOG.error("Invalid Razorpay webhook signature");
            return;
        }

        JSONObject event = new JSONObject(payload);
        String eventType = event.getString("event");

        JSONObject paymentEntity =
                event.getJSONObject("payload")
                        .getJSONObject("payment")
                        .getJSONObject("entity");

        String orderId = paymentEntity.optString("order_id");
        String paymentId = paymentEntity.optString("id");
        String paymentStatus = paymentEntity.optString("status");
        PaymentDetails paymentDetails = paymentDetailsRepo.findByOrderId(orderId);

        if (paymentDetails == null)
        {
            LOG.error("Payment details not found for orderId: {}", orderId);
            return;
        }

        switch (eventType)
        {
            case "payment.captured":
                paymentDetails.setPaymentStatus(PaymentStatus.PAYMENT_SUCCESS.displayCode);
                paymentDetails.setPaymentId(paymentId);
                break;

            case "payment.failed":
                paymentDetails.setPaymentStatus(PaymentStatus.PAYMENT_FAILED.displayCode);
                paymentDetails.setPaymentId(paymentId);
                break;

            default:
                LOG.info("Unhandled Razorpay event: {}", eventType);
                return;
        }
        paymentDetailsRepo.save(paymentDetails);
    }
}
