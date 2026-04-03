package myspring.test;

import myspring.annotations.MyAutowired;
import myspring.annotations.MyComponent;
import myspring.annotations.MyScope;

@MyComponent
@MyScope("prototype") // 用来测试 prototype
public class AppController {

    @MyAutowired
    private TaskService taskService;

    public void handle() {
        System.out.println(taskService.execute());
    }
}