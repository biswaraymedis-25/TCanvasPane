package javafx.drawing_pane_image.utils;


import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;

public class ImageUtils {

    public static byte[] imageToBytes(Image image) {
        if (image == null) return null;
        try {
            BufferedImage bImage = SwingFXUtils.fromFXImage(image, null);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(bImage, "png", bos);
            return bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Image bytesToImage(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            System.err.println("⚠️ bytesToImage: Received null or empty byte array");
            return null;
        }
        try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes)) {
            BufferedImage bimg = ImageIO.read(bis);
            if (bimg == null) {
                System.err.println("❌ ImageIO.read() returned null – image may be corrupted or unsupported format.");
                return null;
            }
            return SwingFXUtils.toFXImage(bimg, null);
        } catch (IOException e) {
            System.err.println("❌ Error converting byte[] to Image: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

}
