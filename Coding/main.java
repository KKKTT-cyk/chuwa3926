public class main {
    public static void main(String[] args) {

        Shape[] shapes = {
            new Rectangle("red", 4, 5),
            new Circle("blue", 3)
        };

        for (Shape s : shapes) {

            System.out.println("Area: " + s.getArea());
            System.out.println("Perimeter: " + s.getPerimeter());

            if (s instanceof Drawable) {
                ((Drawable) s).draw();
            }

            System.out.println();
        }

        Product p1 = new Product("P001", "Laptop", 999.99);
        Product p2 = new Product("P001", "Phone", 599.99);

        System.out.println("equals: " + p1.equals(p2));

        System.out.println("hashCode p1: " + p1.hashCode());
        System.out.println("hashCode p2: " + p2.hashCode());

        System.out.println(p1);
        System.out.println(p2);
    }
}
