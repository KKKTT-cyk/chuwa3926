package myspring.test;

import myspring.annotations.MyAutowired;
import myspring.annotations.MyComponent;

@MyComponent
public class TaskService {

    @MyAutowired
    private TaskRepository taskRepository;

    public String execute() {
        return "service->" + taskRepository.fetch();
    }
}