package com.example.service;

import io.micronaut.runtime.context.scope.Refreshable;

@Refreshable
public class ServiceG {

    public String process() {
        return "G";
    }
}
