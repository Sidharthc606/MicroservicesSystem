package com.example.studentservice.controller;

import com.example.studentservice.dto.StudentDTO;
import com.example.studentservice.entity.Student;
import com.example.studentservice.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentDTO addStudent(@RequestBody StudentDTO dto) {
        Student student = new Student();
        BeanUtils.copyProperties(dto, student);
        Student saved = service.addStudent(student);
        BeanUtils.copyProperties(saved, dto);
        return dto;
    }

    @GetMapping("/{id}")
    public StudentDTO getStudent(@PathVariable Long id) {
        Student student = service.getStudentById(id);
        StudentDTO dto = new StudentDTO();
        BeanUtils.copyProperties(student, dto);
        return dto;
    }

    @GetMapping
    public List<StudentDTO> getAllStudents() {
        return service.getAllStudents().stream().map(student -> {
            StudentDTO dto = new StudentDTO();
            BeanUtils.copyProperties(student, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @PutMapping("/{id}")
    public StudentDTO updateStudent(@PathVariable Long id, @RequestBody StudentDTO dto) {
        Student updated = new Student();
        BeanUtils.copyProperties(dto, updated);
        Student saved = service.updateStudent(id, updated);
        BeanUtils.copyProperties(saved, dto);
        return dto;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
    }
}
