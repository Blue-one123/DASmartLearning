package com.smartlearning.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ImageUploadService
 * Requirements: 1.3, 2.3, 10.2
 */
class ImageUploadServiceTest {
    
    private ImageUploadService imageUploadService;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        imageUploadService = new ImageUploadService();
        // Set upload directory to temp directory for testing
        ReflectionTestUtils.setField(imageUploadService, "uploadDir", tempDir.toString());
    }
    
    // ==================== File Type Validation Tests ====================
    
    @Test
    void shouldAcceptValidJpegFile() {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );
        
        assertDoesNotThrow(() -> imageUploadService.validateFileType(file));
    }
    
    @Test
    void shouldAcceptValidPngFile() {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.png",
            "image/png",
            "test image content".getBytes()
        );
        
        assertDoesNotThrow(() -> imageUploadService.validateFileType(file));
    }
    
    @Test
    void shouldAcceptValidGifFile() {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.gif",
            "image/gif",
            "test image content".getBytes()
        );
        
        assertDoesNotThrow(() -> imageUploadService.validateFileType(file));
    }
    
    @Test
    void shouldRejectInvalidContentType() {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.pdf",
            "application/pdf",
            "test content".getBytes()
        );
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> imageUploadService.validateFileType(file)
        );
        
        assertTrue(exception.getMessage().contains("Invalid file type"));
    }
    
    @Test
    void shouldRejectInvalidExtension() {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.txt",
            "image/jpeg",
            "test content".getBytes()
        );
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> imageUploadService.validateFileType(file)
        );
        
        assertTrue(exception.getMessage().contains("Invalid file extension"));
    }
    
    @Test
    void shouldRejectNullFile() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> imageUploadService.validateFileType(null)
        );
        
        assertTrue(exception.getMessage().contains("cannot be null"));
    }
    
    @Test
    void shouldRejectEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            new byte[0]
        );
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> imageUploadService.validateFileType(file)
        );
        
        assertTrue(exception.getMessage().contains("cannot be null or empty"));
    }
    
    // ==================== File Size Validation Tests ====================
    
    @Test
    void shouldAcceptFileSizeUnder5MB() {
        byte[] content = new byte[4 * 1024 * 1024]; // 4MB
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            content
        );
        
        assertDoesNotThrow(() -> imageUploadService.validateFileSize(file));
    }
    
    @Test
    void shouldRejectFileSizeOver5MB() {
        byte[] content = new byte[6 * 1024 * 1024]; // 6MB
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            content
        );
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> imageUploadService.validateFileSize(file)
        );
        
        assertTrue(exception.getMessage().contains("exceeds maximum allowed size"));
    }
    
    // ==================== Upload Tests ====================
    
    @Test
    void shouldUploadValidFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );
        
        String imageUrl = imageUploadService.upload(file);
        
        assertNotNull(imageUrl);
        assertTrue(imageUrl.contains("test"));
        assertTrue(imageUrl.endsWith(".jpg"));
        
        // Verify file exists
        Path uploadedFile = Paths.get(imageUrl);
        assertTrue(Files.exists(uploadedFile));
    }
    
    @Test
    void shouldCreateUploadDirectoryIfNotExists() throws IOException {
        // Set a non-existent directory
        Path newDir = tempDir.resolve("new_upload_dir");
        ReflectionTestUtils.setField(imageUploadService, "uploadDir", newDir.toString());
        
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );
        
        String imageUrl = imageUploadService.upload(file);
        
        assertNotNull(imageUrl);
        assertTrue(Files.exists(newDir));
    }
    
    @Test
    void shouldRejectUploadOfInvalidFileType() {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.pdf",
            "application/pdf",
            "test content".getBytes()
        );
        
        assertThrows(IllegalArgumentException.class, () -> imageUploadService.upload(file));
    }
    
    @Test
    void shouldRejectUploadOfOversizedFile() {
        byte[] content = new byte[6 * 1024 * 1024]; // 6MB
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            content
        );
        
        assertThrows(IllegalArgumentException.class, () -> imageUploadService.upload(file));
    }
    
    // ==================== Delete Tests ====================
    
    @Test
    void shouldDeleteExistingFile() throws IOException {
        // First upload a file
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );
        
        String imageUrl = imageUploadService.upload(file);
        
        // Verify file exists
        Path uploadedFile = Paths.get(imageUrl);
        assertTrue(Files.exists(uploadedFile));
        
        // Delete the file
        boolean deleted = imageUploadService.delete(imageUrl);
        
        assertTrue(deleted);
        assertFalse(Files.exists(uploadedFile));
    }
    
    @Test
    void shouldReturnFalseWhenDeletingNonExistentFile() throws IOException {
        String nonExistentPath = tempDir.resolve("nonexistent.jpg").toString();
        
        boolean deleted = imageUploadService.delete(nonExistentPath);
        
        assertFalse(deleted);
    }
    
    @Test
    void shouldReturnFalseWhenDeletingNullPath() throws IOException {
        boolean deleted = imageUploadService.delete(null);
        
        assertFalse(deleted);
    }
    
    @Test
    void shouldReturnFalseWhenDeletingEmptyPath() throws IOException {
        boolean deleted = imageUploadService.delete("");
        
        assertFalse(deleted);
    }
    
    // ==================== Unique Filename Generation Tests ====================
    
    @Test
    void shouldGenerateUniqueFilename() {
        String filename1 = imageUploadService.generateUniqueFilename("test.jpg");
        String filename2 = imageUploadService.generateUniqueFilename("test.jpg");
        
        assertNotNull(filename1);
        assertNotNull(filename2);
        assertNotEquals(filename1, filename2);
        assertTrue(filename1.endsWith(".jpg"));
        assertTrue(filename2.endsWith(".jpg"));
    }
    
    @Test
    void shouldPreserveFileExtension() {
        String filename = imageUploadService.generateUniqueFilename("myimage.png");
        
        assertTrue(filename.endsWith(".png"));
    }
    
    @Test
    void shouldSanitizeSpecialCharacters() {
        String filename = imageUploadService.generateUniqueFilename("my image!@#$%.jpg");
        
        // Should not contain special characters except underscore and hyphen
        assertFalse(filename.contains("!"));
        assertFalse(filename.contains("@"));
        assertFalse(filename.contains("#"));
        assertFalse(filename.contains("$"));
        assertFalse(filename.contains("%"));
        assertFalse(filename.contains(" "));
    }
    
    @Test
    void shouldIncludeUUIDAndTimestamp() {
        String filename = imageUploadService.generateUniqueFilename("test.jpg");
        
        // Should contain UUID (36 chars) and timestamp (14 chars)
        // Format: UUID_timestamp_name.ext
        String[] parts = filename.split("_");
        assertTrue(parts.length >= 3);
        assertEquals(36, parts[0].length()); // UUID length
        assertEquals(14, parts[1].length()); // Timestamp length (yyyyMMddHHmmss)
    }
    
    @Test
    void shouldThrowExceptionForNullFilename() {
        assertThrows(
            IllegalArgumentException.class,
            () -> imageUploadService.generateUniqueFilename(null)
        );
    }
    
    @Test
    void shouldThrowExceptionForEmptyFilename() {
        assertThrows(
            IllegalArgumentException.class,
            () -> imageUploadService.generateUniqueFilename("")
        );
    }
}
