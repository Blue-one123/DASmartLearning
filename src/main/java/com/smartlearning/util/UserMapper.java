package com.smartlearning.util;

import com.smartlearning.dto.UserDTO;
import com.smartlearning.entity.Student;
import com.smartlearning.entity.Teacher;
import com.smartlearning.entity.User;

public class UserMapper {
    
    public static UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }
        
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole().name());
        dto.setIsActive(user.getIsActive());
        dto.setAvatar(user.getAvatar());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        
        // Add Student-specific fields
        if (user instanceof Student) {
            Student student = (Student) user;
            dto.setStudentCode(student.getStudentCode());
            dto.setDateOfBirth(student.getDateOfBirth() != null ? student.getDateOfBirth().toString() : null);
            dto.setGender(student.getGender());
            dto.setTotalXP(student.getTotalXP());
            dto.setLevel(student.getLevel());
            dto.setStreak(student.getStreak());
        }
        
        // Add Teacher-specific fields
        if (user instanceof Teacher) {
            Teacher teacher = (Teacher) user;
            dto.setTeacherCode(teacher.getTeacherCode());
            dto.setSpecialization(teacher.getSpecialization());
        }
        
        return dto;
    }
}
