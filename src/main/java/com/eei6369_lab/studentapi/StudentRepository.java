package com.eei6369_lab.studentapi;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data generates the implementation at runtime, giving us
 * findAll, findById, save, existsById, deleteById, etc. for free.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {
}
