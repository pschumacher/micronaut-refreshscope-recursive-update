package com.example.service;

import io.micronaut.runtime.context.scope.Refreshable;
import jakarta.annotation.PostConstruct;

@Refreshable
public class ServiceA {
    private final ServiceB serviceB;
    private String value;

    public ServiceA(ServiceB serviceB) {
        this.serviceB = serviceB;
    }

    @PostConstruct
    void init() {
        this.value = serviceB.process();
    }

    public String process() {
        return "A->" + value;
    }
}
