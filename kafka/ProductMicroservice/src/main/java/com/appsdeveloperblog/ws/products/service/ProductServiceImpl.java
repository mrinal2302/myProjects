package com.appsdeveloperblog.ws.products.service;

import com.appsdeveloperblog.ws.products.rest.CreateProductRestModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.sql.SQLOutput;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class ProductServiceImpl implements ProductService{

    private final Logger Logger = LoggerFactory.getLogger(this.getClass());
    KafkaTemplate<String,ProductCreatedEvent> kafkaTemplate;

    public ProductServiceImpl(KafkaTemplate<String, ProductCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public String createProduct(CreateProductRestModel productRestModel) {
        System.out.println("Inside createProduct in serviceeeeeeeee");
        String productId = UUID.randomUUID().toString();
        ProductCreatedEvent productCreatedEvent = new ProductCreatedEvent(productId,productRestModel.getTitle(),
                productRestModel.getPrice(),
                productRestModel.getQuantity());
        //Synchronously(Not wait for result)
        //kafkaTemplate.send("product-created-events-topic",productId,productCreatedEvent);

        //Asynchronously(Notify when its complete)
        System.out.println("Before Completable Future");
        CompletableFuture<SendResult<String,ProductCreatedEvent>> future =kafkaTemplate.send("product-created-events-topic",productId,productCreatedEvent);
        future.whenComplete((result,exception)->{
            if(exception != null){
                Logger.error("Failed to send message  "+exception.getMessage());
            }else{
                Logger.info("Message sent Successfully  "+ result.getProducerRecord());
            }
        });
       // future.join();
        Logger.info("Returning ProductID");
        return productId;
    }
}
