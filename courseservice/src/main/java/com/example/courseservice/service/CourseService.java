package com.example.courseservice.service;

import com.example.courseservice.entity.Course;
import com.example.courseservice.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository repository;

    public Course addCourse(Course course) {
        return repository.save(course);
    }

    public Course getCourseById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public List<Course> getAllCourses() {
        return repository.findAll();
    }

    public Course updateCourse(Long id, Course courseDetails) {
        return repository.findById(id).map(course -> {
            course.setCourseName(courseDetails.getCourseName());
            course.setDuration(courseDetails.getDuration());
            return repository.save(course);
        }).orElse(null);
    }

    public boolean deleteCourse(Long id) {
        return repository.findById(id).map(course -> {
            repository.delete(course);
            return true;
        }).orElse(false);
    }
}
