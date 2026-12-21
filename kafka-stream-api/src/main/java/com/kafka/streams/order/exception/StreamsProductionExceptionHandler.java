package com.kafka.streams.order.exception;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.streams.errors.ErrorHandlerContext;
import org.apache.kafka.streams.errors.ProductionExceptionHandler;
import java.util.Map;

// Thrown when we have issues connecting to Kafka topic while writing the aggregated data to the output topic.
@Slf4j
public class StreamsProductionExceptionHandler implements ProductionExceptionHandler {

  @Override
  public Response handleError(ErrorHandlerContext context, ProducerRecord<byte[], byte[]> record, Exception exception) {
    log.error(
        "Production error. Topic={}, partition={}, offset={}",
        record.topic(),
        record.partition(),
        record.key(),
        exception
    );
    return Response.resume();
  }

  @Override
  public void configure(Map<String, ?> map) {

  }
}