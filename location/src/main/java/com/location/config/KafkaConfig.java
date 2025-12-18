package com.location.config;

import com.location.dto.DriverLocationEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    private final String bootstrapServers = "172.27.216.159:9092";

    // PRODUCER CONFIG
    @Bean
    public ProducerFactory<String, DriverLocationEvent> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        // We use the constructor-based approach to avoid deprecated warnings
        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(), new JsonSerializer<DriverLocationEvent>());
    }

    @Bean
    public KafkaTemplate<String, DriverLocationEvent> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    // CONSUMER CONFIG
    @Bean
    public ConsumerFactory<String, DriverLocationEvent> consumerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "location-group");

        // Setup JSON Deserializer with Trusted Packages
        JsonDeserializer<DriverLocationEvent> deserializer = new JsonDeserializer<>(DriverLocationEvent.class);
        deserializer.addTrustedPackages("com.location.dto");
        deserializer.setUseTypeHeaders(false); // Helps avoid "Class Not Found" errors if packages differ

        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, DriverLocationEvent> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, DriverLocationEvent> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }
}