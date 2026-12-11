package com.app.redis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * API response and the object is stored in Redis and never the JPA Entity.
 * A JPA Entity is a live object managed by Hibernate. A DTO is a plain, flat data. Redis must store plain data,
 * and the API must return plain data.
 * Entity carry Hibernate baggage. It can be a proxy object, it can hold a link to the persistence context. Problem is during serialization.
 * Proxy classes can have hidden fields that can leak into the JSON.
 */
public record EmpReq(@NotBlank @Size(max = 100) String empName, @NotBlank @Size(max = 100) String jobTitle, @NotNull Long deptId) {}
