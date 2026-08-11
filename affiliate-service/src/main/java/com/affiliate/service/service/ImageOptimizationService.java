package com.affiliate.service.service;

/**
 * Caps oversized raster images to a sane maximum dimension and recompresses
 * JPEGs at a fixed quality. Re-encoding through {@link java.awt.image.BufferedImage}
 * also strips EXIF metadata as a side effect (the JDK's JPEG writer doesn't
 * carry it over), which is a meaningful privacy win for user-uploaded photos
 * (GPS/location tags, camera serial, etc.) even though it isn't the primary goal.
 */
public interface ImageOptimizationService {

    OptimizedImage optimize(byte[] original, String extension);
}
