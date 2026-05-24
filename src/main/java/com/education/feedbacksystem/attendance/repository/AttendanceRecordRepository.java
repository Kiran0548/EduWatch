package com.education.feedbacksystem.attendance.repository;

import com.education.feedbacksystem.attendance.entity.AttendanceRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, UUID> {

    Optional<AttendanceRecord> findByClassScheduleIdAndStudentIdAndClassDate(UUID classScheduleId, UUID studentId, LocalDate classDate);

    List<AttendanceRecord> findByStudentId(UUID studentId);

    List<AttendanceRecord> findByStudentIdAndClassScheduleTeacherIdAndClassScheduleSubjectId(UUID studentId, UUID teacherId, UUID subjectId);

    void deleteByStudentId(UUID studentId);
}
