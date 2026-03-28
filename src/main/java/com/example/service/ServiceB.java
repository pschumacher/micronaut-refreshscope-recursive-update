package com.example.service;

import io.micronaut.runtime.context.scope.Refreshable;
import jakarta.annotation.PostConstruct;

@Refreshable
public class ServiceB {
    private final ServiceC serviceC;
    private String value;

    public ServiceB(ServiceC serviceC) {
        this.serviceC = serviceC;
    }

    @PostConstruct
    void init() {
        this.value = serviceC.process();
    }

    public String process() {
        return "B->" + value;
    }
}
