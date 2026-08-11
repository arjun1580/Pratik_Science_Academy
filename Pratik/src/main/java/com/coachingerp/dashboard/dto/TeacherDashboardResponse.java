package com.coachingerp.dashboard.dto;

import com.coachingerp.exam.dto.ExamResponse;
import java.util.List;

public record TeacherDashboardResponse(
        long assignedStudents,
        long todayAttendanceCount,
        List<ExamResponse> upcomingExams
) {
}
