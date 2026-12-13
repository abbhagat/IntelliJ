package lld.apigateway;

import java.util.Map;

public record RateLimiter(Map<String, Integer> rateLimiter) {

  public boolean allowRequest(Request request) {
    String clientId = request.headers().get("client-id");
    rateLimiter.put(clientId, rateLimiter.getOrDefault(clientId, 0) + 1);
    return rateLimiter.get(clientId) <= 5;
  }
}
