package com.app.redis.dto;

import com.app.redis.model.Department;

// API response and the Object stored in Redis cache(never the JPA entity)
public record DeptRes(Long deptId, String deptName, String deptLoc) {

  public static DeptRes from(Department department) {
    return new DeptRes((long) department.getDeptId(), department.getDeptName(), department.getDeptLoc());
  }
}
