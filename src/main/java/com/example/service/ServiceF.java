package com.example.service;

import io.micronaut.runtime.context.scope.Refreshable;
import jakarta.annotation.PostConstruct;

@Refreshable
public class ServiceF {
    private final ServiceG serviceG;
    private String value;

    public ServiceF(ServiceG serviceG) {
        this.serviceG = serviceG;
    }

    @PostConstruct
    void init() {
        this.value = serviceG.process();
    }

    public String process() {
        return "F->" + value;
    }
}
