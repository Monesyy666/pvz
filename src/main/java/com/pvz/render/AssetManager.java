package com.pvz.render;

import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import org.w3c.dom.Node;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * 美术资源管理器 —— 统一从 classpath 的 /images 目录加载图片与 GIF 序列帧。
 *
 * 静态图片（背景、卡片、结算面板）按原样缓存；GIF 用 ImageIO 逐帧解码成
 * JavaFX Image，并读取每帧的延迟时间，交给 {@link Sprite} 循环播放。
 * 资源只加载一次，之后所有植物/僵尸共用同一份帧数据。
 */
public final class AssetManager {

    private static final String PREFIX = "/images/";
    private static final AssetManager INSTANCE = new AssetManager();

    private final Map<String, Image> images = new HashMap<>();
    private final Map<String, Sprite> sprites = new HashMap<>();

    private AssetManager() {
        // GIF 帧直接从内存解码，避免在临时目录生成缓存文件
        ImageIO.setUseCache(false);
    }

    public static AssetManager get() {
        return INSTANCE;
    }

    /** 加载一张静态图片（jpg/png），例如背景、卡片、结算面板。 */
    public Image image(String name) {
        Image cached = images.get(name);
        if (cached != null) {
            return cached;
        }
        URL url = AssetManager.class.getResource(PREFIX + name);
        if (url == null) {
            throw new IllegalStateException("找不到图片资源: " + PREFIX + name);
        }
        Image img = new Image(url.toExternalForm(), false);
        images.put(name, img);
        return img;
    }

    /**
     * 加载一段动画：gif 逐帧解码，其它格式当作静态图处理。
     * 路径相对于 /images，例如 "plants/sunflower.gif"。
     */
    public Sprite sprite(String name) {
        Sprite cached = sprites.get(name);
        if (cached != null) {
            return cached;
        }
        Sprite sprite = name.toLowerCase().endsWith(".gif") ? loadGif(name) : Sprite.single(image(name));
        sprites.put(name, sprite);
        return sprite;
    }

    private Sprite loadGif(String name) {
        URL url = AssetManager.class.getResource(PREFIX + name);
        if (url == null) {
            throw new IllegalStateException("找不到 GIF 资源: " + PREFIX + name);
        }
        try (InputStream in = url.openStream();
             ImageInputStream iis = ImageIO.createImageInputStream(in)) {
            ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
            try {
                reader.setInput(iis, false, false);
                int count = reader.getNumImages(true);
                Image[] frames = new Image[count];
                long[] delays = new long[count];
                for (int i = 0; i < count; i++) {
                    BufferedImage frame = reader.read(i);
                    frames[i] = toFxImage(frame);
                    delays[i] = frameDelayMs(reader, i);
                }
                return new Sprite(frames, delays);
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new IllegalStateException("加载 GIF 失败: " + name, e);
        }
    }

    private static long frameDelayMs(ImageReader reader, int index) throws IOException {
        IIOMetadata metadata = reader.getImageMetadata(index);
        Node root = metadata.getAsTree("javax_imageio_gif_image_1.0");
        Node gce = child(root, "GraphicControlExtension");
        if (gce != null && gce.getAttributes() != null) {
            Node delay = gce.getAttributes().getNamedItem("delayTime");
            if (delay != null) {
                try {
                    // GIF 延迟单位是 1/100 秒
                    int centis = Integer.parseInt(delay.getNodeValue());
                    return centis <= 0 ? 100 : centis * 10L;
                } catch (NumberFormatException ignored) {
                    // 继续使用默认帧间隔
                }
            }
        }
        return 100;
    }

    private static Node child(Node parent, String name) {
        for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (name.equals(n.getNodeName())) {
                return n;
            }
        }
        return null;
    }

    private static Image toFxImage(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        int[] pixels = src.getRGB(0, 0, w, h, null, 0, w);
        WritableImage image = new WritableImage(w, h);
        image.getPixelWriter().setPixels(0, 0, w, h,
                PixelFormat.getIntArgbInstance(), pixels, 0, w);
        return image;
    }
}
