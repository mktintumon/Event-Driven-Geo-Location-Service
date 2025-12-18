package com.location.controller;

import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.redis.connection.RedisGeoCommands.GeoLocation;

import java.util.List;

@RestController
@RequestMapping("/customer")
public class CustomerController {
    private final StringRedisTemplate redisTemplate;
    private static final String KEY = "drivers:locations";

    public CustomerController(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping("/nearby")
    public List<String> findNearByDrivers(@RequestParam double lon, @RequestParam double lat){
        GeoResults<GeoLocation<String>> results =
                redisTemplate.opsForGeo().radius(
                        KEY,
                        new Circle(new Point(lon, lat), new Distance(5, Metrics.KILOMETERS))
                );

        if (results == null) {
            return List.of();
        }

        return results.getContent().stream().map(x -> x.getContent().getName()).toList();

    }
}
