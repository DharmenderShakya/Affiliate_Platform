package com.affiliate.service.service.impl;

import com.affiliate.service.exception.MediaStorageException;
import com.affiliate.service.service.ThumbnailService;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ThumbnailServiceImpl implements ThumbnailService {

    @Override
    public byte[] generateThumbnail(byte[] image, int maxDimension) {
        try {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(image));
            if (source == null) {
                throw new MediaStorageException("Cannot generate thumbnail: content is not a decodable raster image");
            }

            int width = source.getWidth();
            int height = source.getHeight();
            double scale = Math.min(1.0, (double) maxDimension / Math.max(width, height));
            int thumbWidth = Math.max(1, (int) Math.round(width * scale));
            int thumbHeight = Math.max(1, (int) Math.round(height * scale));

            BufferedImage thumbnail = new BufferedImage(thumbWidth, thumbHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = thumbnail.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, thumbWidth, thumbHeight);
            g.drawImage(source, 0, 0, thumbWidth, thumbHeight, null);
            g.dispose();

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(thumbnail, "jpg", output);
            return output.toByteArray();
        } catch (IOException ex) {
            throw new MediaStorageException("Failed to generate thumbnail", ex);
        }
    }
}
