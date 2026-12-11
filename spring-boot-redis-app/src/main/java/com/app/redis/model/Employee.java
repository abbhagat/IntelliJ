package com.app.redis.model;

import jakarta.persistence.*;
import lombok.Getter;
import java.io.Serial;
import java.io.Serializable;

@Entity
@Getter
@Table(name = "EMPLOYEE")
public class Employee implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "EMP_ID")
  private Long empId;

  @Column(name = "EMP_NAME", nullable = false, length = 100)
  private String empName;

  @Column(name = "JOB_TITLE", nullable = false, length = 100)
  private String jobTitle;

  @Column(name = "DEPT_ID", nullable = false)
  private Long deptId;

  protected Employee() {}

  public Employee(String empName, String jobTitle, Long deptId) {
    this.empName  = empName;
    this.jobTitle = jobTitle;
  }

  public void update(String empName, String jobTitle, Long deptId) {
    this.empName  = empName;
    this.jobTitle = jobTitle;
    this.deptId = deptId;
  }

}
