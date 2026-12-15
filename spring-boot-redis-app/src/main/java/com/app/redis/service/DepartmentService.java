package com.app.redis.service;

import com.app.redis.cache.DepartmentCache;
import com.app.redis.dto.DepartmentRequest;
import com.app.redis.dto.DepartmentResponse;
import com.app.redis.exception.DepartmentNotFoundException;
import com.app.redis.model.Department;
import com.app.redis.repository.DepartmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * The service uses Spring's cache abstraction. @Cacheable reads the shared cache before invoking the method;
 *
 * @CacheEvict invalidates a cached entry after a successful method invocation.
 */
@Slf4j
@Service
public class DepartmentService extends AbstractCrudService<Long, Department, DepartmentRequest, DepartmentResponse> {

  private final DepartmentRepository repository;

  public DepartmentService(DepartmentRepository repository, DepartmentCache cache) {
    super(repository, cache);
    this.repository = repository;
  }


  @Override
  protected Department newEntity(DepartmentRequest request) {
    return new Department(request.deptName(), request.deptLoc());
  }

  @Override
  protected void applyUpdate(Department entity, DepartmentRequest request) {
    entity.update(request.deptName(), request.deptLoc());
  }

  @Override
  protected DepartmentResponse toResponse(Department entity) {
    return DepartmentResponse.from(entity);
  }

  @Override
  protected Long idOf(DepartmentResponse response) {
    return response.deptId();
  }

  @Override
  protected Optional<Department> findOrUpdate(Long id) {
    return repository.findByIdForUpdate(id);
  }

  @Override
  protected RuntimeException notFound(Long id) {
    return new DepartmentNotFoundException(id);
  }
}
