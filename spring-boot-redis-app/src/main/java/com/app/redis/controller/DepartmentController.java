package com.app.redis.controller;

import com.app.redis.dto.DepartmentRequest;
import com.app.redis.dto.DepartmentResponse;
import com.app.redis.service.DepartmentService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/departments")
@ConditionalOnExpression("'${app.workload:all' != 'warmer'")
public class DepartmentController extends AbstractCrudController<Long, DepartmentRequest, DepartmentResponse> {

  public DepartmentController(DepartmentService service) {
    super(service);
  }

  @Override
  protected Long idOf(DepartmentResponse response) {
    return null;
  }
}
