package com.eei6369_lab.studentapi;

/**
 * Response body returned by the API.
 *
 * <p>Returning this DTO instead of the JPA entity decouples the public API
 * contract from the database model: a new column on the entity is never
 * exposed by accident. The JSON shape is {"id","name","email","course"}.
 *
 * @param id     database-generated id
 * @param name   student name
 * @param email  student email
 * @param course course code
 */
public record StudentResponse(Long id, String name, String email, String course) {

    /** Converts a Student entity into the response DTO. */
    public static StudentResponse from(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getEmail(), s.getCourse());
    }
}
