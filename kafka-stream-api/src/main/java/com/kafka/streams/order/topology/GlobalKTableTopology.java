package com.kafka.streams.order.topology;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.*;
import org.springframework.stereotype.Component;
import static com.kafka.streams.order.launcher.TopicUtil.GLOBAL_WORDS;

@Slf4j
@Component
public class GlobalKTableTopology {

  public static Topology buildTopology() {
    StreamsBuilder streamsBuilder = new StreamsBuilder();
    Consumed<String, String> consumed = Consumed.with(Serdes.String(), Serdes.String());
    GlobalKTable<String, String> wordsGlobalTable = streamsBuilder.globalTable(GLOBAL_WORDS, consumed, Materialized.as("word-global-store"));
    log.info("Global K Table Store name {}", wordsGlobalTable.queryableStoreName());
    return streamsBuilder.build();
  }
}
