package com.location.service;

import com.location.dto.DriverLocationEvent;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class LocationConsumer {

    private static final String KEY = "drivers:locations";
    private final StringRedisTemplate redisTemplate;

    public LocationConsumer(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @KafkaListener(
            topics = "driver-location-updates",
            groupId = "location-group"
    )
    public void consume(DriverLocationEvent event) {

        System.out.println("Kafka consumer received: " + event);

        redisTemplate.opsForGeo().add(
                KEY,
                new Point(event.getLongitude(), event.getLatitude()),
                event.getDriverId()
        );
    }
}