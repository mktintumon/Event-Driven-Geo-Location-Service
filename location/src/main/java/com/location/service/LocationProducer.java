package com.location.service;

import com.location.dto.DriverLocationEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class LocationProducer {
    private final KafkaTemplate<String, DriverLocationEvent> kafkaTemplate;

    public LocationProducer(KafkaTemplate<String, DriverLocationEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendLocation(DriverLocationEvent event){
        kafkaTemplate.send("driver-location-updates" , event.getDriverId(), event);
    }

}
