package com.example.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic topics(){
        return TopicBuilder.name("test")
                .partitions(10)//split topic into 10 partitions
                .build();
    }

    @Bean
    public NewTopic jsonTopics(){
        return TopicBuilder.name("test_json")
                .partitions(10)//split topic into 10 partitions
                .build();
    }
}
