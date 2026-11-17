package com.eei6369_lab.studentapi;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for creating or updating a student (POST / PUT).
 *
 * <p>This DTO (Data Transfer Object) prevents mass assignment (CWE-915,
 * Sonar rule java:S4684): it only contains the fields a client is allowed to
 * send. There is no id field, so clients cannot set the id or any other
 * entity field; the controller copies only name, email and course into the
 * JPA entity.
 *
 * @param name   student name, required, max 100 characters
 * @param email  student email, required, valid email format, max 255 characters
 * @param course course code, required, max 50 characters
 */
public record StudentRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 50) String course) {
}
