package com.example.enrollmentservice.service;

import com.example.enrollmentservice.dto.CourseDTO;
import com.example.enrollmentservice.dto.EnrollmentResponseDTO;
import com.example.enrollmentservice.dto.StudentDTO;
import com.example.enrollmentservice.entity.Enrollment;
import com.example.enrollmentservice.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository repository;
    private final RestTemplate restTemplate;

    @Value("${services.student}")
    private String studentServiceUrl;

    @Value("${services.course}")
    private String courseServiceUrl;

    public Enrollment enrollStudent(Long studentId, Long courseId) {
        ResponseEntity<StudentDTO> studentResp =
                restTemplate.getForEntity(studentServiceUrl + "/" + studentId, StudentDTO.class);
        if (!studentResp.getStatusCode().is2xxSuccessful() || studentResp.getBody() == null) {
            throw new IllegalArgumentException("Student not found");
        }

        ResponseEntity<CourseDTO> courseResp =
                restTemplate.getForEntity(courseServiceUrl + "/" + courseId, CourseDTO.class);
        if (!courseResp.getStatusCode().is2xxSuccessful() || courseResp.getBody() == null) {
            throw new IllegalArgumentException("Course not found");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        return repository.save(enrollment);
    }

    public EnrollmentResponseDTO getEnrollments(Long studentId) {
        StudentDTO student = restTemplate.getForObject(studentServiceUrl + "/" + studentId, StudentDTO.class);
        if (student == null) throw new IllegalArgumentException("Student not found");

        List<Enrollment> enrollments = repository.findByStudentId(studentId);

        List<String> courseNames = enrollments.stream()
                .map(e -> restTemplate.getForObject(courseServiceUrl + "/" + e.getCourseId(), CourseDTO.class))
                .filter(c -> c != null)
                .map(CourseDTO::getCourseName)
                .toList();

        return new EnrollmentResponseDTO(student.getName(), courseNames);
    }
}
