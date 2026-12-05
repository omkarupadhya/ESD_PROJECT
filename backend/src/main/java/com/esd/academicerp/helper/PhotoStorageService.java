package com.esd.academicerp.helper;

import com.esd.academicerp.exception.FileStorageException;
import com.esd.academicerp.exception.InvalidFileException;
import com.esd.academicerp.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

/**
 * Stores photographs as files on disk and returns the relative path that is saved
 * in the database (students.photograph_path). The image is NEVER stored in the database (no BLOB / bytea).
 * <p>
 * Layout:  {app.upload-dir}/students/imt2024001-&lt;uuid&gt;.jpg
 */
@Component
public class PhotoStorageService {

    private static final Logger log = LoggerFactory.getLogger(PhotoStorageService.class);
    private static final String STUDENT_FOLDER = "students";

    private final Path rootDir;
    private final long maxPhotoSize;

    public PhotoStorageService(@Value("${app.upload-dir}") String uploadDir,
                               @Value("${app.max-photo-size}") long maxPhotoSize) {
        this.rootDir = Path.of(uploadDir).toAbsolutePath().normalize();
        this.maxPhotoSize = maxPhotoSize;
        try {
            Files.createDirectories(rootDir.resolve(STUDENT_FOLDER));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create upload directory " + rootDir, e);
        }
        log.info("Photographs will be stored in {}", rootDir);
    }

    /** Checks presence, size, and that the bytes really are a JPEG or PNG image. Returns the file extension. */
    public String validate(MultipartFile photo) {
        if (photo == null || photo.isEmpty()) {
            throw new InvalidFileException("Photograph is required");
        }
        if (photo.getSize() > maxPhotoSize) {
            throw new InvalidFileException("Photograph must be at most " + (maxPhotoSize / (1024 * 1024)) + " MB");
        }
        byte[] bytes;
        try {
            bytes = photo.getBytes();
        } catch (IOException e) {
            throw new InvalidFileException("Could not read the uploaded photograph");
        }
        String extension = detectExtension(bytes);
        if (extension == null) {
            throw new InvalidFileException("Photograph must be a JPEG or PNG image");
        }
        try (InputStream in = new ByteArrayInputStream(bytes)) {
            if (ImageIO.read(in) == null) {
                throw new InvalidFileException("Photograph file is corrupted or not a valid image");
            }
        } catch (IOException e) {
            throw new InvalidFileException("Photograph file is corrupted or not a valid image");
        }
        return extension;
    }

    /** Validates and writes the photo; returns the relative path to save in the DB, e.g. "students/imt2024001-1f2e....jpg". */
    public String store(MultipartFile photo, String rollNumber) {
        String extension = validate(photo);
        String fileName = rollNumber.toLowerCase(Locale.ROOT) + "-" + UUID.randomUUID() + "." + extension;
        String relativePath = STUDENT_FOLDER + "/" + fileName;
        Path target = resolveSafely(relativePath);
        try (InputStream in = photo.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileStorageException("Could not save the photograph on the server", e);
        }
        return relativePath;
    }

    /** Loads a stored photo for download. */
    public Resource load(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            throw new ResourceNotFoundException("No photograph has been uploaded");
        }
        Path file = resolveSafely(relativePath);
        if (!Files.isRegularFile(file)) {
            throw new ResourceNotFoundException("Photograph file not found on the server");
        }
        return new PathResource(file);
    }

    /** Deletes a stored photo; used to clean up when the DB transaction rolls back. Never throws. */
    public void deleteQuietly(String relativePath) {
        if (relativePath == null) return;
        try {
            Files.deleteIfExists(resolveSafely(relativePath));
        } catch (Exception e) {
            log.warn("Could not delete photograph {}: {}", relativePath, e.getMessage());
        }
    }

    public MediaType mediaTypeOf(String relativePath) {
        String lower = relativePath.toLowerCase(Locale.ROOT);
        return lower.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
    }

    /** Resolves a relative path inside the upload folder and blocks "../" path traversal. */
    private Path resolveSafely(String relativePath) {
        Path resolved = rootDir.resolve(relativePath).normalize();
        if (!resolved.startsWith(rootDir)) {
            throw new InvalidFileException("Invalid photograph path");
        }
        return resolved;
    }

    /** Identifies the image type from its first bytes ("magic numbers"), not from the file name. */
    static String detectExtension(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "png";
        }
        return null;
    }
}
