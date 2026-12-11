package com.app.redis.dto;

import com.app.redis.model.Employee;

// API response and the Object stored in Redis cache(never the JPA entity)
public record EmpRes(Long empId, String empName, String jobTitle, Long deptId) {

  public static EmpRes from(Employee emp) {
    return new EmpRes(emp.getEmpId(), emp.getEmpName(), emp.getJobTitle(), emp.getDeptId());
  }
}
