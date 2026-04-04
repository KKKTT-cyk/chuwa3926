package com.example.demo;

import com.example.ioc.MyAutowired;
import com.example.ioc.MyComponent;

@MyComponent
public class UserService {
    @MyAutowired
    private UserRepository userRepository;

    @MyAutowired
    private RequestIdGenerator requestIdGenerator;

    public String describe() {
        return "UserService@" + System.identityHashCode(this)
                + " repoId=" + userRepository.getRepoId()
                + " requestId=" + requestIdGenerator.getRequestId();
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public RequestIdGenerator getRequestIdGenerator() {
        return requestIdGenerator;
    }
}
