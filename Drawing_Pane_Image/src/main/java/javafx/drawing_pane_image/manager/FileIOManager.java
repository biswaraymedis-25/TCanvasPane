package javafx.drawing_pane_image.manager;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoException; // Import KryoException
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import javafx.drawing_pane_image.core.IDrawTool;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.drawing_pane_image.model.AnnotationDocument; // Import AnnotationDocument
import javafx.drawing_pane_image.model.AppState;
import javafx.drawing_pane_image.modules.angleshape.DrawAngle;
import javafx.drawing_pane_image.modules.lineshape.DrawLine;
import javafx.drawing_pane_image.utils.SerializablePoint;
import org.objenesis.strategy.StdInstantiatorStrategy;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileIOManager {
    private final Kryo kryo;

    public FileIOManager() {
        kryo = new Kryo();
        kryo.setRegistrationRequired(false); // Keeping this as in your file
        registerAllClasses();
    }

    private void registerAllClasses() {
        // Updated registrations
        kryo.register(AppState.class);
        // kryo.register(ShapeElement.class); // Remove old registration
        kryo.register(IDrawTool.class); // Register the new interface
        kryo.register(DrawLine.class); // Register concrete class
        kryo.register(DrawAngle.class); // Register concrete class
        kryo.register(SerializablePoint.class);
        kryo.register(ArrayList.class);
        kryo.register(byte[].class);
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
    }

    // New method to load the old AnnotationDocument format
    public AnnotationDocument loadAnnotationDocument(File file) throws IOException {
        System.out.println("🟡 Trying to load as AnnotationDocument from: " + file.getAbsolutePath());
        Kryo oldKryo = new Kryo(); // Create a separate Kryo instance

        // Register classes as they were expected in the AnnotationDocument format
        oldKryo.register(AnnotationDocument.class);
        oldKryo.register(ArrayList.class); // Shapes were likely stored in ArrayList
        oldKryo.register(DrawLine.class);
        oldKryo.register(DrawAngle.class);
        oldKryo.register(SerializablePoint.class);
        oldKryo.register(byte[].class);
        oldKryo.setInstantiatorStrategy(new StdInstantiatorStrategy());

        try (Input input = new Input(new FileInputStream(file))) {
            AnnotationDocument loadedDoc = oldKryo.readObject(input, AnnotationDocument.class);
            System.out.println("✅ Loaded AnnotationDocument successfully.");
            return loadedDoc;
        } catch (Exception e) {
            System.err.println("❌ Failed to load AnnotationDocument:");
            e.printStackTrace();
            throw e; // Re-throw to be handled by the caller
        }
    }

    // Existing method for loading the current AppState format
    public AppState loadState(File file) throws IOException {
        System.out.println("🟡 Trying to load from: " + file.getAbsolutePath());
        try (Input input = new Input(new FileInputStream(file))) {
            AppState loadedState = kryo.readObject(input, AppState.class);
            System.out.println("✅ Loaded AppState successfully.");
            return loadedState;
        } catch (KryoException e) { // Catch KryoException specifically for type mismatches
            System.err.println("🟡 KryoException while loading AppState (might be old format): " + e.getMessage());
            throw e; // Re-throw KryoException so caller knows it wasn't a generic IO error
        } catch (Exception e) {
            System.err.println("❌ Failed to load AppState (unexpected error):");
            e.printStackTrace();
            throw e; // Re-throw other exceptions
        }
    }

    // Keep your existing saveState, convertImageToBytes, convertBytesToImage methods
    public void saveState(File file, List<IDrawTool> shapes, Image image) throws IOException {
        byte[] imageBytes = convertImageToBytes(image);
        try (Output output = new Output(new FileOutputStream(file))) {
            kryo.writeObject(output, new AppState(shapes, imageBytes));
            System.out.println("✅ Drawing saved to: " + file.getAbsolutePath());
        }
    }

    private byte[] convertImageToBytes(Image image) throws IOException {
        if (image == null) return null;
        BufferedImage bImage = SwingFXUtils.fromFXImage(image, null);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bImage, "png", baos);
        return baos.toByteArray();
    }

    public Image convertBytesToImage(byte[] bytes) throws IOException {
        if (bytes == null) return null;
        ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
        BufferedImage bufferedImage = ImageIO.read(bais);
        return SwingFXUtils.toFXImage(bufferedImage, null);
    }
}