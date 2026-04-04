package com.example.ioc;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MyBeanFactory {
    private final Map<String, BeanDefinition> beanDefinitions = new HashMap<>();
    private final Map<String, Object> singletonObjects = new ConcurrentHashMap<>();

    public MyBeanFactory(String basePackage) {
        scan(basePackage);
    }

    public Object getBean(String name) {
        BeanDefinition def = beanDefinitions.get(name);
        if (def == null) {
            throw new RuntimeException("No bean named '" + name + "'");
        }
        if ("single".equals(def.getScope())) {
            return singletonObjects.computeIfAbsent(name, n -> createBean(def));
        }
        if ("prototype".equals(def.getScope())) {
            return createBean(def);
        }
        throw new RuntimeException("Unknown scope: " + def.getScope());
    }

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> type) {
        String name = null;
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitions.entrySet()) {
            if (type.isAssignableFrom(entry.getValue().getBeanClass())) {
                if (name != null) {
                    throw new RuntimeException("Multiple beans found for type: " + type.getName());
                }
                name = entry.getKey();
            }
        }
        if (name == null) {
            throw new RuntimeException("No bean found for type: " + type.getName());
        }
        return (T) getBean(name);
    }

    private Object createBean(BeanDefinition def) {
        try {
            Object instance = def.getBeanClass().getDeclaredConstructor().newInstance();
            injectFields(instance);
            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create bean: " + def.getBeanClass().getName(), e);
        }
    }

    private void injectFields(Object instance) throws IllegalAccessException {
        Field[] fields = instance.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(MyAutowired.class)) {
                Object dependency = getBean(field.getType());
                field.setAccessible(true);
                field.set(instance, dependency);
            }
        }
    }

    private void scan(String basePackage) {
        String path = basePackage.replace('.', '/');
        try {
            Enumeration<URL> resources = Thread.currentThread().getContextClassLoader().getResources(path);
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                if ("file".equals(url.getProtocol())) {
                    String filePath = decode(url.getFile());
                    scanDirectory(new File(filePath), basePackage);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to scan package: " + basePackage, e);
        }
    }

    private void scanDirectory(File dir, String basePackage) throws ClassNotFoundException {
        if (!dir.exists()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, basePackage + "." + file.getName());
            } else if (file.getName().endsWith(".class")) {
                String className = basePackage + "." + file.getName().replace(".class", "");
                Class<?> clazz = Class.forName(className);
                if (clazz.isAnnotationPresent(MyComponent.class)) {
                    String beanName = resolveBeanName(clazz);
                    String scope = resolveScope(clazz);
                    beanDefinitions.put(beanName, new BeanDefinition(clazz, scope));
                }
            }
        }
    }

    private String resolveBeanName(Class<?> clazz) {
        MyComponent comp = clazz.getAnnotation(MyComponent.class);
        if (comp != null && !comp.value().trim().isEmpty()) {
            return comp.value().trim();
        }
        String simple = clazz.getSimpleName();
        return Character.toLowerCase(simple.charAt(0)) + simple.substring(1);
    }

    private String resolveScope(Class<?> clazz) {
        MyScope scope = clazz.getAnnotation(MyScope.class);
        if (scope == null || scope.value().trim().isEmpty()) {
            return "single";
        }
        return scope.value().trim();
    }

    private String decode(String filePath) throws UnsupportedEncodingException {
        return URLDecoder.decode(filePath, "UTF-8");
    }
}
