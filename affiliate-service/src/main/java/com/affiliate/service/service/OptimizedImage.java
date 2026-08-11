package com.affiliate.service.service;

// width/height are non-null only when content was a decodable raster image
// (JPG/JPEG/PNG); non-raster types (WEBP/SVG/...) pass through unchanged
// with null dimensions.
public record OptimizedImage(byte[] content, Integer width, Integer height) {
}
