package com.affiliate.service.service.impl;

import com.affiliate.service.exception.MediaStorageException;
import com.affiliate.service.service.ImageOptimizationService;
import com.affiliate.service.service.OptimizedImage;
import org.springframework.stereotype.Service;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Set;

@Service
public class ImageOptimizationServiceImpl implements ImageOptimizationService {

    // Only JPG/JPEG/PNG are decodable via the JDK's built-in ImageIO plugins
    // without extra dependencies - WEBP/SVG pass through untouched (SVG is a
    // vector/XML format ImageIO can't rasterize at all; WEBP needs a codec
    // plugin this project doesn't depend on).
    private static final Set<String> RASTER_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png");
    private static final Set<String> COMPRESSIBLE_EXTENSIONS = Set.of("jpg", "jpeg");
    private static final int MAX_IMAGE_DIMENSION = 2560;
    private static final float JPEG_COMPRESSION_QUALITY = 0.75f;

    @Override
    public OptimizedImage optimize(byte[] original, String extension) {
        if (!RASTER_IMAGE_EXTENSIONS.contains(extension.toLowerCase())) {
            return new OptimizedImage(original, null, null);
        }

        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(original));
            if (image == null) {
                return new OptimizedImage(original, null, null);
            }

            BufferedImage capped = capDimensions(image);
            boolean wasResized = capped != image;
            boolean isJpeg = COMPRESSIBLE_EXTENSIONS.contains(extension.toLowerCase());

            byte[] finalContent;
            if (isJpeg) {
                finalContent = encodeJpeg(toRgb(capped));
            } else if (wasResized) {
                finalContent = encodePng(capped);
            } else {
                finalContent = original;
            }

            return new OptimizedImage(finalContent, capped.getWidth(), capped.getHeight());
        } catch (IOException ex) {
            throw new MediaStorageException("Failed to optimize uploaded image", ex);
        }
    }

    private BufferedImage capDimensions(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int maxDimension = Math.max(width, height);
        if (maxDimension <= MAX_IMAGE_DIMENSION) {
            return image;
        }

        double scale = (double) MAX_IMAGE_DIMENSION / maxDimension;
        int newWidth = Math.max(1, (int) Math.round(width * scale));
        int newHeight = Math.max(1, (int) Math.round(height * scale));

        BufferedImage resized = new BufferedImage(newWidth, newHeight,
                image.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image, 0, 0, newWidth, newHeight, null);
        g.dispose();
        return resized;
    }

    private byte[] encodeJpeg(BufferedImage image) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(JPEG_COMPRESSION_QUALITY);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(output)) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
        return output.toByteArray();
    }

    private byte[] encodePng(BufferedImage image) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }

    // JPEG has no alpha channel - flatten onto a white background first so a
    // source image with transparency (e.g. a PNG being re-encoded as JPEG)
    // doesn't come out corrupted.
    private BufferedImage toRgb(BufferedImage image) {
        if (!image.getColorModel().hasAlpha()) {
            return image;
        }
        BufferedImage rgbImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgbImage.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.drawImage(image, 0, 0, null);
        g.dispose();
        return rgbImage;
    }
}
