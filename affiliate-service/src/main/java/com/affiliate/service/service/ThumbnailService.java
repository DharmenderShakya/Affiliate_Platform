package com.affiliate.service.service;

public interface ThumbnailService {

    /**
     * Generates a JPEG thumbnail, scaled so its longest side is at most
     * maxDimension (aspect ratio preserved). Throws MediaStorageException if
     * image isn't a decodable raster image.
     */
    byte[] generateThumbnail(byte[] image, int maxDimension);
}
