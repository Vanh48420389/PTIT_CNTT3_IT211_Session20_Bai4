package org.example.it211_session20_bai4.service;

import lombok.RequiredArgsConstructor;
import org.example.it211_session20_bai4.client.CertificateClient;
import org.example.it211_session20_bai4.mdel.dto.CertRequest;
import org.example.it211_session20_bai4.mdel.dto.CertResponse;
import org.example.it211_session20_bai4.mdel.dto.ProgressResponse;
import org.example.it211_session20_bai4.mdel.entity.Enrollment;
import org.example.it211_session20_bai4.mdel.entity.Student;
import org.example.it211_session20_bai4.repository.EnrollmentRepository;
import org.example.it211_session20_bai4.repository.StudentRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyService {
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CertificateClient certificateClient;

    public ProgressResponse getMyProgress() {
        Student currentStudent = getCurrentStudent();
        List<Enrollment> enrollments = enrollmentRepository.findAllByStudent(currentStudent);

        int totalLessonsCompleted = enrollments.stream()
                .mapToInt(Enrollment::getLessonsCompleted)
                .sum();

        List<String> graduatedCourses = enrollments.stream()
                .filter(e -> e.getLessonsCompleted() == e.getCourse().getTotalLessons())
                .map(e -> e.getCourse().getTitle())
                .collect(Collectors.toList());

        return new ProgressResponse(totalLessonsCompleted, graduatedCourses);
    }

    public CertResponse claimCertificate(Long courseId) {
        Student currentStudent = getCurrentStudent();

        Enrollment enrollment = enrollmentRepository.findAllByStudent(currentStudent).stream()
                .filter(e -> e.getCourse().getId().equals(courseId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Student not enrolled in this course"));

        if (enrollment.getLessonsCompleted() < enrollment.getCourse().getTotalLessons()) {
            throw new RuntimeException("CourseNotCompletedException: You must complete 100% of the lessons.");
        }

        CertRequest request = new CertRequest(currentStudent.getFullName(), enrollment.getCourse().getTitle());
        return certificateClient.generateCertificate(request);
    }

    private Student getCurrentStudent() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return studentRepository.findByEmail(email).orElseThrow();
    }
}