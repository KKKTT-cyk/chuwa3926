package myspring.context;

import myspring.annotations.MyComponent;
import myspring.annotations.MyScope;
import myspring.beanfactory.MyBeanFactory;

public class MyApplicationContext {
    private MyBeanFactory beanFactory = new MyBeanFactory();


    public MyApplicationContext(Class<?>... classes) {

        for (Class<?> clazz : classes) {

            // 只处理标注了 @MyComponent 的类
            if (!clazz.isAnnotationPresent(MyComponent.class)) {
                continue;
            }   

            // 如果不存在，新建 component，并注册到 BeanFactory 中
            MyComponent component = clazz.getAnnotation(MyComponent.class);

            // 获取 bean 的名字，优先使用 @MyComponent 注解的 value 属性，如果没有指定，则使用类名（首字母小写）
            String beanName = component.value();

            if (beanName == null || beanName.equals("")) {
                beanName = lowerFirst(clazz.getSimpleName());
            }

            // 获取 scope，默认为 singleton
            String scope = "singleton"; // 默认

            if (clazz.isAnnotationPresent(MyScope.class)) {
                MyScope myScope = clazz.getAnnotation(MyScope.class);
                scope = myScope.value();
            }

            // 注册 Bean
            beanFactory.registerBean(beanName, clazz, scope);

            System.out.println("[MySpring] Registered bean: "
                                + beanName + " | scope=" + scope);


        }
    }

    public Object getBean(String name) {
        return beanFactory.getBean(name);
    }

    public Object getBean(Class<?> type) {
        return beanFactory.getBean(type);
    }



    // camelCase 
    private String lowerFirst(String name) {
    if (name == null || name.length() == 0) return name;
    return Character.toLowerCase(name.charAt(0)) + name.substring(1);
}
}
