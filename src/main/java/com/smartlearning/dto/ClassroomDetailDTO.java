package com.smartlearning.dto;

import java.util.List;

public class ClassroomDetailDTO extends ClassroomDTO {
    private List<StudentSummaryDTO> students;
    private ClassroomStatsDTO stats;

    // Constructors
    public ClassroomDetailDTO() {
        super();
    }

    // Getters and Setters
    public List<StudentSummaryDTO> getStudents() {
        return students;
    }

    public void setStudents(List<StudentSummaryDTO> students) {
        this.students = students;
    }

    public ClassroomStatsDTO getStats() {
        return stats;
    }

    public void setStats(ClassroomStatsDTO stats) {
        this.stats = stats;
    }
}
