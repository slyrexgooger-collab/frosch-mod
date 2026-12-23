package de.slyrex.frosch.feature;

import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A picture or an animated GIF of the player, cut to the shape of a cape. */
final class OwnPicture implements Cape.Frames {
    private static final int MAX_FRAMES = 240, MAX_SIDE = 4096;

    private final List<int[]> frames = new ArrayList<>();
    /** End time of every frame in seconds. */
    private final List<Float> ends = new ArrayList<>();

    static boolean fits(String file) {
        return file.toLowerCase(Locale.ROOT).matches(".+\\.(png|jpe?g|gif)");
    }

    OwnPicture(Path file) throws IOException {
        try (ImageInputStream in = ImageIO.createImageInputStream(file.toFile())) {
            if (in == null) throw new IOException("not readable");
            var readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) throw new IOException("not a picture");
            ImageReader r = readers.next();
            try {
                r.setInput(in);
                if (r.getWidth(0) > MAX_SIDE || r.getHeight(0) > MAX_SIDE) throw new IOException("too big");
                if (r.getFormatName().equalsIgnoreCase("gif")) gif(r);
                else add(r.read(0), 1);
            } finally {
                r.dispose();
            }
        }
        if (frames.isEmpty()) throw new IOException("no frames");
    }

    /** A GIF stores only what changes, so every frame is drawn on top of the ones before. */
    private void gif(ImageReader r) throws IOException {
        int w = r.getWidth(0), h = r.getHeight(0);
        int n = Math.min(MAX_FRAMES, r.getNumImages(true));
        for (int i = 0; i < n; i++) {
            NamedNodeMap at = part(r.getImageMetadata(i), "ImageDescriptor");
            w = Math.max(w, number(at, "imageLeftPosition") + r.getWidth(i));
            h = Math.max(h, number(at, "imageTopPosition") + r.getHeight(i));
        }
        BufferedImage all = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = all.createGraphics();
        for (int i = 0; i < n; i++) {
            NamedNodeMap at = part(r.getImageMetadata(i), "ImageDescriptor"), control = part(r.getImageMetadata(i), "GraphicControlExtension");
            String after = control == null ? "" : control.getNamedItem("disposalMethod").getNodeValue();
            int x = number(at, "imageLeftPosition"), y = number(at, "imageTopPosition"), delay = number(control, "delayTime");
            BufferedImage part = r.read(i), before = null;
            if (after.equals("restoreToPrevious")) {
                before = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                before.createGraphics().drawImage(all, 0, 0, null);
            }
            g.drawImage(part, x, y, null);
            add(all, delay <= 1 ? 0.1f : delay / 100f);
            if (after.equals("restoreToBackgroundColor")) {
                g.setComposite(AlphaComposite.Clear);
                g.fillRect(x, y, part.getWidth(), part.getHeight());
                g.setComposite(AlphaComposite.SrcOver);
            } else if (before != null) {
                g.setComposite(AlphaComposite.Src);
                g.drawImage(before, 0, 0, null);
                g.setComposite(AlphaComposite.SrcOver);
            }
        }
        g.dispose();
    }

    private static NamedNodeMap part(IIOMetadata data, String name) {
        for (Node n = data.getAsTree(data.getNativeMetadataFormatName()).getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n.getNodeName().equals(name)) return n.getAttributes();
        }
        return null;
    }

    private static int number(NamedNodeMap map, String key) {
        Node n = map == null ? null : map.getNamedItem(key);
        return n == null ? 0 : Integer.parseInt(n.getNodeValue());
    }

    /** Cuts the middle of a picture to 10:16. A real cape texture (64 x 32) keeps its own layout. */
    private void add(BufferedImage src, float seconds) {
        int w = src.getWidth(), h = src.getHeight(), x = 0, y = 0, cw = w, ch = h;
        if (w == 2 * h && w % 64 == 0) {
            int k = w / 64;
            x = k;
            y = k;
            cw = 10 * k;
            ch = 16 * k;
        } else if (w * 16 > h * 10) {
            cw = Math.max(1, h * 10 / 16);
            x = (w - cw) / 2;
        } else {
            ch = Math.max(1, w * 16 / 10);
            y = (h - ch) / 2;
        }
        // big pictures are halved step by step, that keeps them clean
        BufferedImage cut = src.getSubimage(x, y, cw, ch);
        while (cut.getWidth() > Cape.W * 2 && cut.getHeight() > Cape.H * 2) cut = scale(cut, cut.getWidth() / 2, cut.getHeight() / 2, true);
        cut = scale(cut, Cape.W, Cape.H, cw > Cape.W);
        frames.add(cut.getRGB(0, 0, Cape.W, Cape.H, null, 0, Cape.W));
        ends.add((ends.isEmpty() ? 0 : ends.get(ends.size() - 1)) + seconds);
    }

    private static BufferedImage scale(BufferedImage src, int w, int h, boolean smooth) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, smooth ? RenderingHints.VALUE_INTERPOLATION_BILINEAR : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setColor(new Color(0x101614));
        g.fillRect(0, 0, w, h);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    @Override
    public void at(float seconds, int[] out) {
        float t = seconds % ends.get(ends.size() - 1);
        int i = 0;
        while (i < ends.size() - 1 && ends.get(i) <= t) i++;
        int[] px = frames.get(i);
        for (int k = 0; k < out.length; k++) out[k] = 0xFF000000 | px[k];
    }
}
