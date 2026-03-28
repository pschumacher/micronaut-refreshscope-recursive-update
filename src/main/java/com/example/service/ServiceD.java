package com.example.service;

import io.micronaut.runtime.context.scope.Refreshable;
import jakarta.annotation.PostConstruct;

@Refreshable
public class ServiceD {
    private final ServiceE serviceE;
    private String value;

    public ServiceD(ServiceE serviceE) {
        this.serviceE = serviceE;
    }

    @PostConstruct
    void init() {
        this.value = serviceE.process();
    }

    public String process() {
        return "D->" + value;
    }
}
