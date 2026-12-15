package com.app.redis.service;

import com.app.redis.cache.AbstractEntityCache;
import com.app.redis.cache.CacheEntry;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Cache aside reads and lock-ordered write through mutations for one table; see{@link AbstractEntityCache} for the consistency rules.
 * All pods share the same Redis, so a committed write is visible to every pod immediately.
 * A table plugs in by supplying the mapping hooks and a {@code SELECT ... FOR UPDATE} lookup that queries entity specific JPQL,
 * so it cannot live in a shared repository interface.
 * @param <ID>  primary key type
 * @param <E>   JPA Entity
 * @param <REQ> create/update payload
 * @param <RES> response DTO, which is also what is cached
 */
@AllArgsConstructor
public abstract class AbstractCrudService<ID, E, REQ, RES> {

  private final JpaRepository<E, ID> jpaRepository;
  private final AbstractEntityCache<ID, RES> cache;

  protected abstract E newEntity(REQ req);

  protected abstract void applyUpdate(E entity, REQ req);

  protected abstract RES toResponse(E entity);

  protected abstract ID idOf(RES res);

  // Row Lock (SELECT ... FOR UPDATE) so concurrent writers of one row publish to Redis in commit order
  protected abstract Optional<E> findOrUpdate(ID id);

  protected abstract RuntimeException notFound(ID id);

  @Transactional
  public RES create(REQ request) {
    E saved = jpaRepository.save(newEntity(request));
    RES response = toResponse(saved);
    cache.publishAfterCommit(idOf(response), response);
    return response;
  }

  /**
   * Intentionally not {@code Transactional} : a cache hit must not borrow a DB connection.
   * Both "found" and "known missing" are served from the cache.
   */
  public RES getById(ID id) {
    CacheEntry<RES> cachedEntry = cache.lookup(id);
    if (cachedEntry != null) {
      return orNotFound(id, cachedEntry.value());
    }
    RES loaded = jpaRepository.findById(id).map(this::toResponse).orElse(null);
    cache.fillIfAbsent(id, loaded);
    return orNotFound(id, loaded);
  }

  @Transactional
  public RES update(ID id, REQ request) {
    E entity = findOrUpdate(id).orElseThrow(() -> notFound(id));
    applyUpdate(entity, request);
    RES response = toResponse(entity);
    cache.publishWhileLocked(id, response);
    return response;
  }

  @Transactional
  public void delete(ID id) {
    E entity = findOrUpdate(id).orElseThrow(() -> notFound(id));
    jpaRepository.delete(entity);
    cache.publishWhileLocked(id, null);
  }

  private RES orNotFound(ID id, RES response) {
    if (response == null) {
      throw notFound(id);
    }
    return response;
  }
}
