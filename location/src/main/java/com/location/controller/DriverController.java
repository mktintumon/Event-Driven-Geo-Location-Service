package com.location.controller;

import com.location.dto.DriverLocationEvent;
import com.location.service.LocationProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/driver")
public class DriverController {
    @Autowired
    private final LocationProducer locationProducer;

    public DriverController(LocationProducer locationProducer) {
        this.locationProducer = locationProducer;
    }

    @PostMapping("/location")
    public String updateLocation(@RequestBody DriverLocationEvent event){
        locationProducer.sendLocation(event);
        return "Location update sent.";
    }

}
