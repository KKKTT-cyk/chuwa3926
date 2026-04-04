package com.example.demo;

import com.example.ioc.MyComponent;

import java.util.UUID;

@MyComponent
public class UserRepository {
    private final String repoId = UUID.randomUUID().toString();

    public String getRepoId() {
        return repoId;
    }
}
