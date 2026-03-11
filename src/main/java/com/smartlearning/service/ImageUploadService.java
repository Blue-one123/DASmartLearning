package com.smartlearning.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service for handling image uploads with validation and storage management.
 * Supports local file storage with configurable upload directory.
 * 
 * Requirements: 1.3, 2.3, 10.2
 */
@Service
public class ImageUploadService {

    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
        "image/jpeg",
        "image/jpg", 
        "image/png",
        "image/gif"
    );
    
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
        ".jpg",
        ".jpeg",
        ".png",
        ".gif"
    );
    
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB in bytes
    
    @Value("${app.upload.dir:uploads/images}")
    private String uploadDir;
    
    /**
     * Validates file type by checking both content type and file extension.
     * 
     * @param file the file to validate
     * @throws IllegalArgumentException if file type is not allowed
     */
    public void validateFileType(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                "Invalid file type. Only JPG, PNG, and GIF images are allowed. Received: " + contentType
            );
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("Filename cannot be null");
        }
        
        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                "Invalid file extension. Only .jpg, .jpeg, .png, and .gif are allowed. Received: " + extension
            );
        }
    }
    
    /**
     * Validates file size.
     * 
     * @param file the file to validate
     * @throws IllegalArgumentException if file size exceeds maximum allowed size
     */
    public void validateFileSize(MultipartFile file) {
        if (file == null) {
            throw new IllegalArgumentException("File cannot be null");
        }
        
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                String.format("File size exceeds maximum allowed size of 5MB. File size: %.2f MB", 
                    file.getSize() / (1024.0 * 1024.0))
            );
        }
    }
    
    /**
     * Uploads a file to the configured storage location.
     * Validates file type and size before uploading.
     * 
     * @param file the file to upload
     * @return the relative path to the uploaded file
     * @throws IOException if an error occurs during file upload
     * @throws IllegalArgumentException if validation fails
     */
    public String upload(MultipartFile file) throws IOException {
        // Validate file
        validateFileType(file);
        validateFileSize(file);
        
        // Generate unique filename
        String uniqueFilename = generateUniqueFilename(file.getOriginalFilename());
        
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Save file
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // Return relative path
        return uploadDir + "/" + uniqueFilename;
    }
    
    /**
     * Deletes a file from storage.
     * 
     * @param filePath the relative path to the file to delete
     * @return true if file was deleted successfully, false if file doesn't exist
     * @throws IOException if an error occurs during file deletion
     */
    public boolean delete(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }
        
        Path path = Paths.get(filePath);
        
        if (!Files.exists(path)) {
            return false;
        }
        
        Files.delete(path);
        return true;
    }
    
    /**
     * Generates a unique filename using UUID, timestamp, and original filename.
     * Format: UUID_timestamp_originalname.ext
     * 
     * @param originalFilename the original filename
     * @return a unique filename
     */
    public String generateUniqueFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new IllegalArgumentException("Original filename cannot be null or empty");
        }
        
        String uuid = UUID.randomUUID().toString();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String extension = getFileExtension(originalFilename);
        String nameWithoutExtension = getFilenameWithoutExtension(originalFilename);
        
        // Sanitize filename - remove special characters except underscore and hyphen
        String sanitizedName = nameWithoutExtension.replaceAll("[^a-zA-Z0-9_-]", "_");
        
        return String.format("%s_%s_%s%s", uuid, timestamp, sanitizedName, extension);
    }
    
    /**
     * Extracts file extension from filename.
     * 
     * @param filename the filename
     * @return the file extension including the dot (e.g., ".jpg")
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
    
    /**
     * Extracts filename without extension.
     * 
     * @param filename the filename
     * @return the filename without extension
     */
    private String getFilenameWithoutExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return filename;
        }
        return filename.substring(0, filename.lastIndexOf("."));
    }
    
    /**
     * Gets the configured upload directory.
     * 
     * @return the upload directory path
     */
    public String getUploadDir() {
        return uploadDir;
    }
}
