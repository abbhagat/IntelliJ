package com.kafka.streams.order.exception;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.streams.errors.ErrorHandlerContext;
import org.apache.kafka.streams.errors.ProductionExceptionHandler;

import java.util.Map;

// Thrown when transformed record in Kafka Stream App is too big to be published or Transient Error while publishing
// record to the Kafka Topic meaning the cluster is down, or it could be a re-balance happening.
@Slf4j
public class StreamsSerializationExceptionHandler implements ProductionExceptionHandler {

  @Override
  public Response handleSerializationError(
      ErrorHandlerContext context,
      ProducerRecord record,
      Exception exception,
      SerializationExceptionOrigin origin) {
    log.error(
        "Serialization exception. Origin: {}, Record: {}",
        origin,
        record,
        exception
    );
    return Response.resume();
  }

  @Override
  public void configure(Map<String, ?> configs) {
    // No custom configuration required
  }
}