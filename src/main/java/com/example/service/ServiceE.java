package com.example.service;

import io.micronaut.runtime.context.scope.Refreshable;
import jakarta.annotation.PostConstruct;

@Refreshable
public class ServiceE {
    private final ServiceF serviceF;
    private String value;

    public ServiceE(ServiceF serviceF) {
        this.serviceF = serviceF;
    }

    @PostConstruct
    void init() {
        this.value = serviceF.process();
    }

    public String process() {
        return "E->" + value;
    }
}
