package ui;

import java.sql.Timestamp;

public class Student {
  private int id;
  private String name;
  private String email;
  private String course;
  private Timestamp createdAt;

  // Constructors
  public Student() {
  }

  public Student(String name, String email, String course) {
    this.name = name;
    this.email = email;
    this.course = course;
  }

  public Student(int id, String name, String email, String course, Timestamp createdAt) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.course = course;
    this.createdAt = createdAt;
  }

  // Getters and Setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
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

  public Timestamp getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Timestamp createdAt) {
    this.createdAt = createdAt;
  }

  @Override
  public String toString() {
    return "Student [id=" + id + ", name=" + name + ", email=" + email +
        ", course=" + course + ", createdAt=" + createdAt + "]";
  }
}