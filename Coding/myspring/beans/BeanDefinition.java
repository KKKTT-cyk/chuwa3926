package myspring.beans;

public class BeanDefinition {
    private Class<?> beanClass;
    private String scope; // singleton or prototype

    public BeanDefinition(Class<?> beanClass, String scope) {
        this.beanClass = beanClass;
        this.scope = scope;
    }

    public Class<?> getBeanClass() {
        return beanClass;
    }

    public String getScope() {
        return scope;
    }

}
