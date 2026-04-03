package myspring.beanfactory;
import java.util.*;

import myspring.annotations.MyAutowired;
import myspring.beans.BeanDefinition;
import java.lang.reflect.Field;
import myspring.annotations.MyAutowired;

public class MyBeanFactory implements BeanFactory{
    private Map<String, Object> singletonObjects = new HashMap<>();
    private Map<String, BeanDefinition> beanDefinitions = new HashMap<>();


    public void registerBean(String name, Class<?> clazz, String scope) {
        BeanDefinition beanDefinition = new BeanDefinition(clazz, scope);
        beanDefinitions.put(name, beanDefinition);
    }

    @Override
    public Object getBean(String name) {
        BeanDefinition bd = beanDefinitions.get(name);

        if(bd.getScope().equals("singleton")) {
            // 如果 singletonObjects 里没有这个 bean，就创建一个新的实例并放到 singletonObjects 里
            if(!singletonObjects.containsKey(name)) {
                Object bean = createBean(bd.getBeanClass());
                singletonObjects.put(name, bean);
            }
            return singletonObjects.get(name);
        }
        else {
            return createBean(bd.getBeanClass());
        }
        
    }

    // Overloading
    // 通过类型获取 Bean
    public Object getBean(Class<?> type) {
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitions.entrySet()) {
            if (entry.getValue().getBeanClass().equals(type)) {
                return getBean(entry.getKey()); // 🔥 调回 name 版本
            }
        }
        throw new RuntimeException("No bean found for type: " + type);
    }

    private Object createBean(Class<?> clazz) {
        // 这里可以使用反射来创建实例
        // 为什么用反射？因为我们在注册Bean的时候只知道它的Class对象，而不知道具体的实例，所以需要通过反射来创建实例。

        try {
            Object bean = clazz.getDeclaredConstructor().newInstance();

            // 这里可以添加一些依赖注入的逻辑，比如扫描字段上的 @MyAutowired 注解，自动注入依赖的Bean
            for(Field field : clazz.getDeclaredFields()) {
                if (field.isAnnotationPresent(MyAutowired.class)) {

                    // 注入前打印日志
                    System.out.println("Injecting dependency: "
                    + field.getType().getSimpleName()
                    + " into "
                    + clazz.getSimpleName());

                    Object dependency = getBean(field.getType()); // 通过类型获取依赖的Bean
                    field.setAccessible(true);
                    field.set(bean, dependency);
                }
            }

            // 创建bean后打印日志
            System.out.println("Creating bean: " + clazz.getSimpleName());

            return bean;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
