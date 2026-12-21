package com.kafka.streams.order.launcher;

import com.kafka.streams.order.exception.StreamsDeserializationErrorHandler;
import com.kafka.streams.order.exception.StreamsProcessorCustomErrorHandler;
import com.kafka.streams.order.exception.StreamsSerializationExceptionHandler;
import com.kafka.streams.order.topology.GreetingsTopology;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.Topology;

import java.util.List;
import java.util.Properties;

import static com.kafka.streams.order.launcher.TopicUtil.*;
import static com.kafka.streams.order.util.Util.BROKER_LIST;
import static com.kafka.streams.order.util.Util.LATEST;

@Slf4j
public class GreetingsStreamApp {

  private static final Properties properties = new Properties();

  static {
    properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "greetings-app");
    properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, BROKER_LIST);
    properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG,   Serdes.StringSerde.class);
    properties.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.StringSerde.class);
    properties.put(StreamsConfig.DESERIALIZATION_EXCEPTION_HANDLER_CLASS_CONFIG, StreamsDeserializationErrorHandler.class);
    properties.put(StreamsConfig.PRODUCTION_EXCEPTION_HANDLER_CLASS_CONFIG, StreamsSerializationExceptionHandler.class);
    properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, LATEST);
    // LATEST   -> all the records will be read after the app gets started
    // EARLIEST -> all the records will be read from  the beginning of the topic

    TopicUtil.createTopics(properties, List.of(GREETING_TOPIC, GREETING_UPPERCASE_TOPIC, GREETING_SPANISH_TOPIC, WORDS));
  }

  public static void main(String[] args) {
    Topology greetingsTopology = GreetingsTopology.buildTopology();
    KafkaStreams kafkaStreams  = new KafkaStreams(greetingsTopology, properties);
    kafkaStreams.setUncaughtExceptionHandler(new StreamsProcessorCustomErrorHandler());
    Runtime.getRuntime().addShutdownHook(new Thread(kafkaStreams::close));  // Release all resources and close the stream gracefully
    try {
      kafkaStreams.start();
    } catch (Exception e) {
      log.error("Exception in starting the stream {}", e.getMessage());
    }
  }
}
