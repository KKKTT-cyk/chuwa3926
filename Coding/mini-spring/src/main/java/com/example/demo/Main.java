package com.example.demo;

import com.example.ioc.MyBeanFactory;

public class Main {
    public static void main(String[] args) {
        MyBeanFactory factory = new MyBeanFactory("com.example");

        UserService service1 = factory.getBean(UserService.class);
        UserService service2 = factory.getBean(UserService.class);

        System.out.println("Singleton UserService? " + (service1 == service2));
        System.out.println("Service1: " + service1.describe());
        System.out.println("Service2: " + service2.describe());

        RequestIdGenerator gen1 = factory.getBean(RequestIdGenerator.class);
        RequestIdGenerator gen2 = factory.getBean(RequestIdGenerator.class);
        System.out.println("Prototype RequestIdGenerator? " + (gen1 != gen2));
        System.out.println("gen1 id: " + gen1.getRequestId());
        System.out.println("gen2 id: " + gen2.getRequestId());

        UserRepository repo1 = service1.getUserRepository();
        UserRepository repo2 = service2.getUserRepository();
        System.out.println("Autowired UserRepository singleton? " + (repo1 == repo2));
    }
}
