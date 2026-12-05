package com.villagex.util;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Validates and persists uploaded documents and product images safely outside the web root.
 */
public final class FileStorageUtil {

    public static final long MAX_DOCUMENT_BYTES = 5L * 1024L * 1024L;
    public static final long MAX_IMAGE_BYTES = 3L * 1024L * 1024L;

    private static final Set<String> ALLOWED_DOC_EXT = Set.of("pdf", "jpg", "jpeg", "png");
    private static final Set<String> ALLOWED_IMAGE_EXT = Set.of("jpg", "jpeg", "png", "webp");

    private FileStorageUtil() {
    }

    public static Path getBaseUploadDir() {
        String configured = ConfigUtil.get("VILLAGEX_UPLOAD_DIR");
        Path base = (configured != null && !configured.isBlank())
                ? Paths.get(configured)
                : Paths.get(System.getProperty("java.io.tmpdir"), "villagex-uploads");
        return base.toAbsolutePath().normalize();
    }

    public static String saveVendorDocument(Part part) throws IOException {
        return savePart(part, "vendor-docs", ALLOWED_DOC_EXT, MAX_DOCUMENT_BYTES);
    }

    public static String saveProductImage(Part part) throws IOException {
        return savePart(part, "product-images", ALLOWED_IMAGE_EXT, MAX_IMAGE_BYTES);
    }

    private static String savePart(Part part, String folder, Set<String> allowedExts, long maxBytes)
            throws IOException {
        if (part == null || part.getSize() <= 0) {
            return null;
        }
        if (part.getSize() > maxBytes) {
            throw new IllegalArgumentException("Uploaded file exceeds maximum allowed size (" + (maxBytes / (1024 * 1024)) + " MB).");
        }
        String submitted = part.getSubmittedFileName();
        String ext = extractExtension(submitted);
        if (ext == null || !allowedExts.contains(ext)) {
            throw new IllegalArgumentException("Unsupported file type. Allowed extensions: " + String.join(", ", allowedExts));
        }

        byte[] header = new byte[12];
        try (InputStream in = part.getInputStream()) {
            int read = in.read(header);
            if (!matchesMagicBytes(ext, header, read)) {
                throw new IllegalArgumentException("File contents do not match the declared file type.");
            }
        }

        Path targetDir = getBaseUploadDir().resolve(folder).normalize();
        Files.createDirectories(targetDir);

        String storedName = UUID.randomUUID() + "." + ext;
        Path dest = targetDir.resolve(storedName).normalize();
        if (!dest.startsWith(targetDir)) {
            throw new SecurityException("Invalid storage path.");
        }

        try (InputStream in = part.getInputStream()) {
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        }
        return folder + "/" + storedName;
    }

    public static Path resolveStoredPath(String relativePath) {
        if (relativePath == null || relativePath.isBlank() || relativePath.contains("..")) {
            return null;
        }
        Path base = getBaseUploadDir();
        Path resolved = base.resolve(relativePath).normalize();
        if (!resolved.startsWith(base) || !Files.isRegularFile(resolved)) {
            return null;
        }
        return resolved;
    }

    public static String contentTypeFor(Path file) {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".pdf")) {
            return "application/pdf";
        }
        if (name.endsWith(".png")) {
            return "image/png";
        }
        if (name.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    private static String extractExtension(String filename) {
        if (filename == null) {
            return null;
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return null;
        }
        return filename.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
    }

    private static boolean matchesMagicBytes(String ext, byte[] header, int read) {
        if (read < 4) {
            return false;
        }
        if ("pdf".equals(ext)) {
            return header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F';
        }
        if ("png".equals(ext)) {
            return (header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G';
        }
        if ("jpg".equals(ext) || "jpeg".equals(ext)) {
            return (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
        }
        if ("webp".equals(ext)) {
            return read >= 12
                    && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
        }
        return false;
    }
}
