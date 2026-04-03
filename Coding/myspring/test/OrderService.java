package myspring.test;

import myspring.annotations.MyAutowired;

public class OrderService {

    @MyAutowired
    UserService userService;

    public void test() {
        System.out.println("OrderService.userService = " + userService);
    }
}
