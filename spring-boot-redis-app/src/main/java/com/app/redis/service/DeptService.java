package com.app.redis.service;

import com.app.redis.model.Department;
import com.app.redis.repository.DeptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * The service uses Spring's cache abstraction. @Cacheable reads the shared cache before invoking the method;
 *
 * @CacheEvict invalidates a cached entry after a successful method invocation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeptService {

  private final DeptRepository deptRepository;

  @Transactional
  @CachePut(cacheNames = "DEPT_CACHE", key = "#result.deptId", unless = "#result == null")
  public Department create(Department department) {
    log.info("Creating department: {}", department.getDeptName());
    return deptRepository.save(department);
  }

  public List<Department> getAllDepartments() {
    return deptRepository.findAll();
  }

  @Cacheable(cacheNames = "DEPT_CACHE", key = "#result.deptId", unless = "#result == null")
  public Department getDepartmentById(long deptId) {
    return deptRepository.findById(deptId).orElseThrow(() -> new RuntimeException("Department not found with ID: " + deptId));
  }

  @Transactional
  @CachePut(cacheNames = "DEPT_CACHE", key = "#result.deptId", condition = "#result != null")
  public Department update(int deptId, Department department) {
    Department dept = getDepartmentById(deptId);
    dept.setDeptName(department.getDeptName());
    dept.setDeptLoc(department.getDeptLoc());
    return deptRepository.save(dept);
  }

  @Transactional
  @CacheEvict(cacheNames = "DEPT_CACHE", key = "#result.deptId", condition = "#result != null")
  public void delete(long deptId) {
    deptRepository.deleteById(deptId);
    log.info("Deleted department with ID: {}", deptId);
  }

}
