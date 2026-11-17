package com.eei6369_lab.studentapi;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * A Student record. JPA maps this class to the "students" table.
 */
@Entity
@Table(name = "students")
public class Student {

    // Primary key; the database generates it (auto-increment / identity column).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @NotBlank: must not be null, empty or only spaces.
    @NotBlank
    private String name;

    // Must be a valid email format, and unique in the table.
    @NotBlank
    @Email
    @Column(unique = true)
    private String email;

    @NotBlank
    private String course;

    // JPA needs a no-argument constructor.
    public Student() {
    }

    public Student(String name, String email, String course) {
        this.name = name;
        this.email = email;
        this.course = course;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }
}
