//Question 11.

interface Drawable {
    void draw();
}

abstract class Shape {
    protected String color;

    public Shape(String color) {
        this.color = color;
    }

    public abstract double getArea();
    public abstract double getPerimeter();

    public String getColor() {
        return color;
    }
}

class Rectangle extends Shape implements Drawable {
    private double width;
    private double height;

    public Rectangle(String color, double width, double height) {
        super(color);
        this.width = width;
        this.height = height;
    }

    @Override
    public double getArea() {
        return width * height;
    }

    @Override
    public double getPerimeter() {
        return 2 * (width + height);
    }

    @Override
    public void draw() {
        System.out.println("Drawing a " + color + " rectangle.");
    }
}

class Circle extends Shape implements Drawable {
    private double radius;

    public Circle(String color, double radius) {
        super(color);
        this.radius = radius;
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public double getPerimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public void draw() {
        System.out.println("Drawing a " + color + " circle.");
    }
}

public class Main {
    public static void main(String[] args) {
        Shape[] shapes = {
            new Rectangle("Red", 1.0, 1.0),
            new Circle("Blue", 1.0)
        };

        for (Shape s : shapes) {
            System.out.println("Shape Color: " + s.getColor());
            System.out.println("Area: " + s.getArea());
            System.out.println("Perimeter: " + s.getPerimeter());

            if (s instanceof Drawable) {
                ((Drawable) s).draw();
            }
        }
    }
}

//Question 12.

class Product {
    private String id;
    private String name;
    private double price;

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Product{id='" + id + "', name='" + name + "', price=" + price + "}";
    }
}

public class Test {
    public static void main(String[] args) {
        Product p1 = new Product("1", "Chuwa", 3500.00);
        Product p2 = new Product("1", "Gaming Laptop", 1500.00);

        System.out.println("Product 1: " + p1);
        System.out.println("Product 2: " + p2);

        System.out.println("Are products equal (by ID)? " + p1.equals(p2));
        System.out.println("Do hashCodes match? " + (p1.hashCode() == p2.hashCode()));
    }
}