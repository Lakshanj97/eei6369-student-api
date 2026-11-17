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
 * Objects are converted to/from JSON automatically.
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repository;

    // Constructor injection: Spring passes in the repository bean.
    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // GET /api/students -> list all students (200 OK).
    @GetMapping
    public List<Student> getAll() {
        return repository.findAll();
    }

    // GET /api/students/{id} -> 200 with the student, or 404 if not found.
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/students -> create a student (201 Created).
    // @Valid runs the entity's validation rules; invalid input returns 400.
    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        student.setId(null); // ignore any id sent by the client; DB generates it
        Student saved = repository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /api/students/{id} -> update an existing student, or 404 if not found.
    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable Long id, @Valid @RequestBody Student input) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setName(input.getName());
                    existing.setEmail(input.getEmail());
                    existing.setCourse(input.getCourse());
                    return ResponseEntity.ok(repository.save(existing));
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
