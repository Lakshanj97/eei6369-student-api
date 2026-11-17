package com.eei6369_lab.studentapi;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for Student CRUD under /api/students.
 * Requests are read into StudentRequest and responses are written from
 * StudentResponse, so the JPA entity Student is never bound directly to JSON.
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repository;

    // Constructor injection: Spring passes in the repository bean.
    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // GET /api/students -> list all students (200 OK), converted to response DTOs.
    @GetMapping
    public List<StudentResponse> getAll() {
        return repository.findAll().stream()
                .map(StudentResponse::from)
                .toList();
    }

    // GET /api/students/{id} -> 200 with the student, or 404 if not found.
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(StudentResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/students -> create a student (201 Created).
    // The body is bound to the StudentRequest DTO, not the entity (prevents mass
    // assignment). @Valid runs the DTO's validation rules; invalid input returns 400.
    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        // Build a NEW entity from the allowed fields only; the database generates the id.
        Student student = new Student(request.name(), request.email(), request.course());
        Student saved = repository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(StudentResponse.from(saved));
    }

    // PUT /api/students/{id} -> update an existing student (200), or 404 if not found.
    // Only name, email and course are copied, so the id can never be changed by the client.
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody StudentRequest request) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setName(request.name());
                    existing.setEmail(request.email());
                    existing.setCourse(request.course());
                    return ResponseEntity.ok(StudentResponse.from(repository.save(existing)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/students/{id} -> 204 No Content, or 404 if not found.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
