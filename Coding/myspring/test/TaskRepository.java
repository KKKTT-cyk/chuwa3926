package myspring.test;

import myspring.annotations.MyComponent;

@MyComponent
public class TaskRepository {

    public String fetch() {
        return "data-from-repo";
    }
}