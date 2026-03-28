package com.example.service;

import io.micronaut.runtime.context.scope.Refreshable;
import jakarta.annotation.PostConstruct;

@Refreshable
public class ServiceC {
    private final ServiceD serviceD;
    private String value;

    public ServiceC(ServiceD serviceD) {
        this.serviceD = serviceD;
    }

    @PostConstruct
    void init() {
        this.value = serviceD.process();
    }

    public String process() {
        return "C->" + value;
    }
}
