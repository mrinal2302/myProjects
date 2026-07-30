package com.example.kafka.kafka;

import com.example.kafka.payload.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class JsonKafkaConsumer {
    private static final Logger log = LoggerFactory.getLogger(JsonKafkaConsumer.class);

    @KafkaListener(topics = "test_json",groupId = "myGroup")
    public void consume(User user){

        log.info(String.format("Json message recieved %s",user.toString()));
    }
}
