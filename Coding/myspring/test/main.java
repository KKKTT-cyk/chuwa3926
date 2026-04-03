package myspring.test;

import myspring.beanfactory.MyBeanFactory;
import myspring.context.MyApplicationContext;

public class main {
        public static void main(String[] args) {


            MyBeanFactory factory = new MyBeanFactory();

            // 注册
            factory.registerBean("userService", UserService.class, "singleton");
            factory.registerBean("orderService", OrderService.class, "prototype");

            // ======================
            // ✅ 测试 1：singleton
            // ======================
            Object u1 = factory.getBean("userService");
            Object u2 = factory.getBean("userService");

            System.out.println("singleton test: " + (u1 == u2)); // true

            // ======================
            // ✅ 测试 2：prototype
            // ======================
            Object o1 = factory.getBean("orderService");
            Object o2 = factory.getBean("orderService");

            System.out.println("prototype test: " + (o1 == o2)); // false

            // ======================
            // 🔥 测试 3：Autowired
            // ======================
            OrderService order = (OrderService) factory.getBean("orderService");

            System.out.println("Autowired test: " + (order.userService != null)); // true

            // 额外验证
            order.userService.sayHello();



            // MyApplicationContext 的整体功能测试, 包括组件扫描、注册、依赖注入、scope 等功能
            MyApplicationContext ctx =
                new MyApplicationContext(
                        TaskRepository.class,
                        TaskService.class,
                        AppController.class
                );

            System.out.println("===== DI TEST =====");

            AppController c1 = (AppController) ctx.getBean("appController");
            c1.handle();

            System.out.println("===== SCOPE TEST =====");

            AppController c2 = (AppController) ctx.getBean("appController");

            System.out.println("Controller same? " + (c1 == c2)); // false

            TaskService s1 = (TaskService) ctx.getBean("taskService");
            TaskService s2 = (TaskService) ctx.getBean("taskService");

            System.out.println("Service same? " + (s1 == s2)); // true
            
        }

}
