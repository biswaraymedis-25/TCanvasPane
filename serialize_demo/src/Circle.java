public class Circle implements Shape, Drawable {
    private static final long serialVersionUID = 1L;

    int radius;

    public Circle(int radius) {
        this.radius = radius;
    }

    @Override
    public void draw() {
        System.out.println("Drawing Circle");
    }

    @Override
    public void render() {
        System.out.println("Rendering Circle");
    }
}
