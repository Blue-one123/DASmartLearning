package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.service.ImageUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for handling image upload operations
 * Requirements: 1.3, 2.3, 10.2
 */
@RestController
@RequestMapping("/images")
@CrossOrigin(origins = "*")
public class ImageUploadController {
    
    @Autowired
    private ImageUploadService imageUploadService;
    
    /**
     * Upload an image file
     * 
     * @param file the image file to upload
     * @return ResponseEntity with upload result
     */
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadImage(
            @RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = imageUploadService.upload(file);
            
            Map<String, String> data = new HashMap<>();
            data.put("imageUrl", imageUrl);
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Image uploaded successfully", data));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (IOException e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, "Failed to upload image: " + e.getMessage(), null));
        }
    }
    
    /**
     * Delete an image file
     * 
     * @param filePath the relative path to the file to delete
     * @return ResponseEntity with deletion result
     */
    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteImage(
            @RequestParam("filePath") String filePath) {
        try {
            boolean deleted = imageUploadService.delete(filePath);
            
            Map<String, Object> data = new HashMap<>();
            data.put("deleted", deleted);
            
            String message = deleted ? "Image deleted successfully" : "Image not found";
            return ResponseEntity.ok(new ApiResponse<>(true, message, data));
        } catch (IOException e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, "Failed to delete image: " + e.getMessage(), null));
        }
    }
}
