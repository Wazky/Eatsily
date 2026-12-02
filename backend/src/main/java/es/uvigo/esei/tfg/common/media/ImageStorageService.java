package es.uvigo.esei.tfg.common.media;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Stores and retrieves uploaded images on the local filesystem, outside the
 * deployed WAR so that files survive redeployments.
 */
public class ImageStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5MB
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(
        Arrays.asList("jpg", "jpeg", "png", "webp")
    );
    private static final Pattern SAFE_FILENAME = Pattern.compile("^[a-fA-F0-9-]+\\.(jpg|jpeg|png|webp)$");

    // Anchored to the user's home directory (not "user.dir"): under the Tomcat/cargo
    // setup used here, the JVM working directory is target/catalina-base, so uploads
    // stored via "user.dir" get wiped by "mvn clean" instead of surviving redeployments.
    private static final Path UPLOAD_DIR = Paths.get(System.getProperty("user.home"), ".eatsily", "uploads");

    /**
     * Reads, validates and stores the given file content, returning the generated
     * file name it was stored under.
     *
     * @param fileContent      the file content stream.
     * @param originalFileName the original file name, used to determine the extension.
     * @return the generated file name the content was stored under.
     * @throws IllegalArgumentException if the file type is not allowed or the file is too large.
     * @throws IOException if the file could not be written to disk.
     */
    public String store(InputStream fileContent, String originalFileName) throws IOException {
        final String extension = extractExtension(originalFileName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Unsupported image type: ." + extension);
        }

        final byte[] bytes = readWithLimit(fileContent);

        Files.createDirectories(UPLOAD_DIR);
        final String storedFileName = UUID.randomUUID().toString() + "." + extension;
        Files.write(UPLOAD_DIR.resolve(storedFileName), bytes);

        return storedFileName;
    }

    /**
     * Resolves a previously stored file by name.
     *
     * @param fileName the stored file name.
     * @return the corresponding {@link File}, or null if the name is not a valid stored file name.
     */
    public File resolve(String fileName) {
        if (fileName == null || !SAFE_FILENAME.matcher(fileName).matches()) {
            return null;
        }
        return UPLOAD_DIR.resolve(fileName).toFile();
    }

    /**
     * Returns the MIME content type for a stored file name based on its extension.
     *
     * @param fileName the stored file name.
     * @return the corresponding MIME type, defaulting to "application/octet-stream".
     */
    public String contentTypeOf(String fileName) {
        final String extension = extractExtension(fileName);
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "webp":
                return "image/webp";
            default:
                return "application/octet-stream";
        }
    }

    private byte[] readWithLimit(InputStream fileContent) throws IOException {
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        final byte[] chunk = new byte[8192];
        int bytesRead;
        long total = 0;

        while ((bytesRead = fileContent.read(chunk)) != -1) {
            total += bytesRead;
            if (total > MAX_FILE_SIZE_BYTES) {
                throw new IllegalArgumentException("Image exceeds the maximum allowed size of 5MB");
            }
            buffer.write(chunk, 0, bytesRead);
        }

        return buffer.toByteArray();
    }

    private String extractExtension(String fileName) {
        if (fileName == null) return "";
        final int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) return "";
        return fileName.substring(dotIndex + 1).toLowerCase();
    }

}