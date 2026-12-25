package com.kafka.streams.order.launcher;

import com.kafka.streams.order.topology.GlobalKTableTopology;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.QueryableStoreType;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import java.util.Properties;
import static com.kafka.streams.order.util.Util.BROKER_LIST;
import static com.kafka.streams.order.util.Util.EARLIEST;

/**
 * Kafka Streams does not allow the same topic to be registered as both a normal source and a GlobalKTable source in the same topology.
 */
@Slf4j
public class GlobalKTableStreamApp {

  private static final Properties config = new Properties();

  static {
    config.put(StreamsConfig.APPLICATION_ID_CONFIG, "globalKTable");
    config.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, BROKER_LIST);
    config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, EARLIEST);
    config.put(StreamsConfig.STATE_DIR_CONFIG, "C:\\kafka-streams-global-state-store");
  }

  @SuppressWarnings("BusyWait")
  public static void main(String[] args) {
    Topology topology         = GlobalKTableTopology.buildTopology();
    KafkaStreams kafkaStreams = new KafkaStreams(topology, config);
    Runtime.getRuntime().addShutdownHook(new Thread(kafkaStreams::close));
    try {
      kafkaStreams.start();
      long timeout = System.currentTimeMillis() + 30_000;  // Wait until Kafka Streams reaches RUNNING state
      while (kafkaStreams.state() != KafkaStreams.State.RUNNING) {
        if (System.currentTimeMillis() > timeout) {
          throw new RuntimeException("Kafka Streams did not reach RUNNING state");
        }
        Thread.sleep(100);
      }
      log.info("Kafka Streams is RUNNING");

      // Query GlobalKTable state store
      QueryableStoreType<ReadOnlyKeyValueStore<String, String>> queryableStoreType = QueryableStoreTypes.keyValueStore();
      StoreQueryParameters<ReadOnlyKeyValueStore<String, String>> globalStoreQueryParameters = StoreQueryParameters.fromNameAndType("word-global-store", queryableStoreType);
      ReadOnlyKeyValueStore<String, String> globalStateStore = kafkaStreams.store(globalStoreQueryParameters);
      log.info("Value of Key KEY_A {} ", globalStateStore.get("KEY_A"));  // Fetch a specific key

      // Fetch all key-value pairs from Global KTable
      try (KeyValueIterator<String, String> iterator = globalStateStore.all()) {
        while (iterator.hasNext()) {
          KeyValue<String, String> entry = iterator.next();
          log.info("Key : {} , Value : {}", entry.key, entry.value);
        }
      }
    } catch (Exception e) {
      log.error("Exception while running Kafka Streams", e);
      kafkaStreams.close();
    }
  }
}
