package com.app.redis.controller;

import com.app.redis.service.AbstractCrudService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;

/**
 * Spring will resolve the generic parameter types(key and payload) from the subclass.
 * @param <ID>
 * @param <REQ>
 * @param <RES>
 */

public abstract class AbstractCrudController<ID, REQ, RES> {

  private final AbstractCrudService<ID, ? , REQ, RES> service;

  public AbstractCrudController(AbstractCrudService<ID, ?, REQ, RES> service) {
    this.service = service;
  }

  // The Key of a created resource, for the Location header
  protected abstract ID idOf(RES response);

  @PostMapping
  public ResponseEntity<RES> create(@Valid @RequestBody REQ request) {
    RES created = service.create(request);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(idOf(created)).toUri();
    return ResponseEntity.created(location).body(created);
  }

  @GetMapping
  public RES get(@PathVariable ID id) {
    return service.getById(id);
  }

  @PutMapping
  public RES update(@PathVariable ID id, @Valid @RequestBody REQ request) {
    return service.update(id, request);
  }

  @DeleteMapping
  public ResponseEntity<RES> delete(@PathVariable ID id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

}
