package com.coachingerp.dashboard.dto;

import com.coachingerp.announcement.dto.AnnouncementResponse;
import com.coachingerp.exam.dto.StudentExamResultResponse;
import java.util.List;

public record StudentDashboardResponse(
        AttendanceSummary attendanceSummary,
        FeeSummary feeSummary,
        List<AnnouncementResponse> recentAnnouncements,
        List<StudentExamResultResponse> latestExamResults
) {
}
