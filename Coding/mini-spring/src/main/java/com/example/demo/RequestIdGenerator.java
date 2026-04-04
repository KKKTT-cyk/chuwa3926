package com.example.demo;

import com.example.ioc.MyComponent;
import com.example.ioc.MyScope;

import java.util.UUID;

@MyComponent
@MyScope("prototype")
public class RequestIdGenerator {
    private final String requestId = UUID.randomUUID().toString();

    public String getRequestId() {
        return requestId;
    }
}
