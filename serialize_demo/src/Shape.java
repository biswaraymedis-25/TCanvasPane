import java.io.Serializable;

interface Shape extends Serializable {
    void draw();
}

interface Drawable extends Serializable {
    void render();
}
