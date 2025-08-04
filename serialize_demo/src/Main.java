import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Main {

    static List<Shape> shapes = new ArrayList<>();

    public static void main(String[] args) {
        // Add shapes to list
        shapes.add(new Angle());
        shapes.add(new Line());
        shapes.add(new Circle(10));

        // Serialize the shape list
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("shapes.ser"))) {
            oos.writeObject(shapes);
            System.out.println("Shapes serialized successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Deserialize the shape list
        List<Shape> deserializedShapes = null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("shapes.ser"))) {
            deserializedShapes = (List<Shape>) ois.readObject();
            System.out.println("Shapes deserialized successfully.");
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        // Print deserialized shapes
        if (deserializedShapes != null) {
            for (Shape shape : deserializedShapes) {
                if (shape instanceof Angle a) {
                    a.draw();
                    System.out.println("Angle shape found");
                } else if (shape instanceof Line l) {
                    l.draw();
                    System.out.println("Line shape found");
                } else if (shape instanceof Circle c) {
                    c.draw();
                    c.render();
                    System.out.println("Circle shape found with radius: " + c.radius);
                }
            }
        }
    }
}
