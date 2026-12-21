package com.kafka.streams.order.exception;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.streams.errors.StreamsException;
import org.apache.kafka.streams.errors.StreamsUncaughtExceptionHandler;

@Slf4j
public class StreamsProcessorCustomErrorHandler implements StreamsUncaughtExceptionHandler {

  @Override
  public StreamThreadExceptionResponse handle(Throwable exception) {
    log.error("Exception in the Application : {} ", exception.getMessage(), exception);
    if (exception instanceof StreamsException) {
      Throwable cause = exception.getCause();
      if (cause.getMessage().equals("Transient Error")) {
        // return StreamThreadExceptionResponse.REPLACE_THREAD;  // provides a new thread for that error, constant retry that failed message until it becomes available
        return StreamThreadExceptionResponse.SHUTDOWN_CLIENT;   //  Shutdown that particular thread that causes the problem
      }
    }
    log.error("Shutdown the client");
    return StreamThreadExceptionResponse.SHUTDOWN_APPLICATION; // Shutdown the whole application. If two tasks are there both will be shutdown.
  }
}
