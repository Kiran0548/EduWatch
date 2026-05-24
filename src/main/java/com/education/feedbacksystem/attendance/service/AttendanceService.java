package com.education.feedbacksystem.attendance.service;

import com.education.feedbacksystem.attendance.dto.AttendanceEligibilityResponse;
import com.education.feedbacksystem.attendance.dto.AttendanceRecordResponse;
import com.education.feedbacksystem.attendance.dto.AttendanceSummaryResponse;
import com.education.feedbacksystem.attendance.dto.AttendanceUploadResponse;
import com.education.feedbacksystem.attendance.dto.AttendanceUploadRowResult;
import com.education.feedbacksystem.attendance.dto.MarkAttendanceRequest;
import com.education.feedbacksystem.attendance.entity.AttendanceRecord;
import com.education.feedbacksystem.attendance.repository.AttendanceRecordRepository;
import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.classmanagement.repository.ClassScheduleRepository;
import com.education.feedbacksystem.common.enums.AttendanceStatus;
import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.student.repository.StudentRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private static final double REQUIRED_ATTENDANCE_PERCENTAGE = 75.0;

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final StudentRepository studentRepository;
    private final ClassScheduleRepository classScheduleRepository;

    public AttendanceRecordResponse markAttendance(MarkAttendanceRequest request) {
        Student student = getStudent(request.getStudentId());
        ClassSchedule classSchedule = getClassSchedule(request.getClassScheduleId());

        AttendanceRecord attendanceRecord = attendanceRecordRepository
                .findByClassScheduleIdAndStudentIdAndClassDate(
                        classSchedule.getId(),
                        student.getId(),
                        request.getClassDate()
                )
                .orElseGet(AttendanceRecord::new);

        attendanceRecord.setClassSchedule(classSchedule);
        attendanceRecord.setStudent(student);
        attendanceRecord.setClassDate(request.getClassDate());
        attendanceRecord.setStatus(request.getStatus());

        return toAttendanceRecordResponse(attendanceRecordRepository.save(attendanceRecord));
    }

    public AttendanceUploadResponse uploadAttendanceCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("CSV file is required.");
        }

        List<AttendanceUploadRowResult> results = new ArrayList<>();
        int totalRows = 0;
        int successfulRows = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null || header.isBlank()) {
                throw new BadRequestException("CSV file is empty.");
            }

            validateHeader(header);

            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }

                totalRows++;
                try {
                    MarkAttendanceRequest request = parseRow(line);
                    markAttendance(request);
                    successfulRows++;
                    results.add(AttendanceUploadRowResult.builder()
                            .rowNumber(rowNumber)
                            .success(true)
                            .message("Attendance imported successfully.")
                            .build());
                } catch (Exception ex) {
                    results.add(AttendanceUploadRowResult.builder()
                            .rowNumber(rowNumber)
                            .success(false)
                            .message(ex.getMessage())
                            .build());
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read attendance CSV file.", ex);
        }

        return AttendanceUploadResponse.builder()
                .totalRows(totalRows)
                .successfulRows(successfulRows)
                .failedRows(totalRows - successfulRows)
                .results(results)
                .build();
    }

    @Transactional(readOnly = true)
    public AttendanceSummaryResponse getStudentSummary(UUID studentId) {
        Student student = getStudent(studentId);
        List<AttendanceRecord> records = attendanceRecordRepository.findByStudentId(studentId);

        long totalClasses = records.size();
        long presentClasses = records.stream().filter(record -> record.getStatus() == AttendanceStatus.PRESENT).count();
        long absentClasses = records.stream().filter(record -> record.getStatus() == AttendanceStatus.ABSENT).count();
        long leaveClasses = records.stream().filter(record -> record.getStatus() == AttendanceStatus.LEAVE).count();

        return AttendanceSummaryResponse.builder()
                .studentId(student.getId())
                .studentName(student.getUser().getFullName())
                .totalClasses(totalClasses)
                .presentClasses(presentClasses)
                .absentClasses(absentClasses)
                .leaveClasses(leaveClasses)
                .attendancePercentage(calculatePercentage(presentClasses, totalClasses))
                .build();
    }

    @Transactional(readOnly = true)
    public AttendanceEligibilityResponse getAttendanceEligibility(UUID studentId, UUID teacherId, UUID subjectId) {
        getStudent(studentId);

        List<AttendanceRecord> records = attendanceRecordRepository
                .findByStudentIdAndClassScheduleTeacherIdAndClassScheduleSubjectId(studentId, teacherId, subjectId);

        long totalClasses = records.size();
        long attendedClasses = records.stream().filter(record -> record.getStatus() == AttendanceStatus.PRESENT).count();
        double percentage = calculatePercentage(attendedClasses, totalClasses);

        return AttendanceEligibilityResponse.builder()
                .studentId(studentId)
                .teacherId(teacherId)
                .subjectId(subjectId)
                .totalClasses(totalClasses)
                .attendedClasses(attendedClasses)
                .attendancePercentage(percentage)
                .eligible(percentage >= REQUIRED_ATTENDANCE_PERCENTAGE)
                .requiredPercentage(REQUIRED_ATTENDANCE_PERCENTAGE)
                .build();
    }

    private Student getStudent(UUID studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
    }

    private ClassSchedule getClassSchedule(UUID classScheduleId) {
        return classScheduleRepository.findById(classScheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Class schedule not found."));
    }

    private AttendanceRecordResponse toAttendanceRecordResponse(AttendanceRecord attendanceRecord) {
        return AttendanceRecordResponse.builder()
                .id(attendanceRecord.getId())
                .classScheduleId(attendanceRecord.getClassSchedule().getId())
                .studentId(attendanceRecord.getStudent().getId())
                .studentName(attendanceRecord.getStudent().getUser().getFullName())
                .classDate(attendanceRecord.getClassDate())
                .status(attendanceRecord.getStatus())
                .createdAt(attendanceRecord.getCreatedAt())
                .updatedAt(attendanceRecord.getUpdatedAt())
                .build();
    }

    private double calculatePercentage(long numerator, long denominator) {
        if (denominator == 0) {
            return 0.0;
        }
        return (numerator * 100.0) / denominator;
    }

    private void validateHeader(String header) {
        String normalized = header.trim().toLowerCase();
        String expected = "classscheduleid,studentid,classdate,status";
        if (!normalized.replace(" ", "").equals(expected)) {
            throw new BadRequestException(
                    "Invalid CSV header. Expected: classScheduleId,studentId,classDate,status"
            );
        }
    }

    private MarkAttendanceRequest parseRow(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 4) {
            throw new BadRequestException("Each CSV row must contain 4 columns.");
        }

        MarkAttendanceRequest request = new MarkAttendanceRequest();
        request.setClassScheduleId(UUID.fromString(parts[0].trim()));
        request.setStudentId(UUID.fromString(parts[1].trim()));
        request.setClassDate(LocalDate.parse(parts[2].trim()));
        request.setStatus(AttendanceStatus.valueOf(parts[3].trim().toUpperCase()));
        return request;
    }
}
