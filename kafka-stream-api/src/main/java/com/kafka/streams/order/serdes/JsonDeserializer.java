package com.kafka.streams.order.serdes;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;
import java.io.IOException;
import static com.kafka.streams.order.util.Util.objectMapper;

@Slf4j
public class JsonDeserializer<T> implements Deserializer<T> {

  private final Class<T> destinationClass;

  public JsonDeserializer(Class<T> destinationClass) {
    this.destinationClass = destinationClass;
  }

  @Override
  public T deserialize(String topic, byte[] data) {
    if (data == null) {
      return null;
    }
    try {
      return objectMapper.readValue(data, destinationClass);
    } catch (IOException e) {
      log.error("IOException in Deserializer: {} ", e.getMessage());
      throw new RuntimeException(e);
    }
  }
}
