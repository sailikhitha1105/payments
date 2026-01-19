package com.payments.repository;

import com.payments.entity.PaymentDetails;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentDetailsRepository
{
    private final MongoTemplate mongoTemplate;
    public PaymentDetailsRepository(MongoTemplate mongoTemplate)
    {
        this.mongoTemplate = mongoTemplate;
    }

    public void save(PaymentDetails paymentDetails)
    {
        mongoTemplate.save(paymentDetails);
    }

    public PaymentDetails findByOrderId(String orderId)
    {
        return mongoTemplate.findOne(new Query().addCriteria(Criteria.where("orderId").is(orderId)), PaymentDetails.class);
    }
}
