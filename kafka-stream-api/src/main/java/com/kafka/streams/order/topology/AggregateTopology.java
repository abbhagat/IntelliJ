package com.kafka.streams.order.topology;

import com.kafka.streams.order.model.AlphabetWordAggregate;
import com.kafka.streams.order.serdes.SerdesFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.KeyValueStore;

/** Aggregation is the concept of combining multiple input values to produce one output. Keys must never be null.
 *  UseCase:
 *  1. Calculating total number of orders made by the company.
 *  2. Calculating total revenues made by the company.
 *  Group the records by Key and then aggregate the records. The aggregated records gets stored in an internal topic.
 */
@Slf4j
public class AggregateTopology {

  private static final StreamsBuilder streamsBuilder = new StreamsBuilder();

  public static Topology buildTopology() {
    KStream<String, String> aggregateStreams = streamsBuilder.stream("words");  // Default Serdes is StringSerde in effect
    aggregateStreams.print(Printed.<String, String>toSysOut().withLabel("aggregate"));
    KGroupedStream<String, String> groupedStream = aggregateStreams.groupByKey(Grouped.with(Serdes.String(), Serdes.String()));
    exploreCount(groupedStream);
    exploreReduce(groupedStream);
    exploreAggregate(groupedStream);
    return streamsBuilder.build();
  }

  public static Topology buildTopologyByValue() {
    KStream<String, String> aggregateStreams = streamsBuilder.stream("words");  // Default Serdes is StringSerde in effect
    aggregateStreams.print(Printed.<String, String>toSysOut().withLabel("aggregate-by-value"));
    KGroupedStream<String, String> groupedStream = aggregateStreams.groupBy((key, value) -> value, Grouped.with(Serdes.String(), Serdes.String()));
    exploreCount(groupedStream);
    exploreReduce(groupedStream);
    return streamsBuilder.build();
  }

  private static void exploreCount(KGroupedStream<String, String> groupedStream) {
    Materialized<String, Long, KeyValueStore<Bytes, byte[]>> materialized = Materialized.as("count-per-alphabet-state-store");
    KTable<String, Long> countByAlphabet = groupedStream.count(Named.as("count-per-alphabet"), materialized);
    countByAlphabet.toStream().print(Printed.<String, Long>toSysOut().withLabel("words-count-per-alphabet"));
  }

  private static void exploreReduce(KGroupedStream<String, String> groupedStream) {
    /*
     * Here value1 = previous value and value2 = current value
     * reduce operator output must be of the same type as th value of the records that we are acting on
     * KEY_A = Apple, KEY_B = Bus,  KEY_A = Alpha, KEY_A = Ant
     * Output -> KEY_A = [Apple, Apple_Alpha, Apple_Alpha_Ant] , KEY_B = Bus
     */
    Reducer<String> reducer = (value1, value2) -> String.join("_", value1.toUpperCase(), value2.toUpperCase());
    KTable<String, String> groupByKeyVal = groupedStream.reduce(reducer, Materialized.as("reduce-per-alphabet-state-store")); // Fault Tolerance
    groupByKeyVal.toStream().print(Printed.<String, String>toSysOut().withLabel("words-reduce-per-alphabet"));
  }

  /**
   *  KEY_A = Apple -> Adam
   *  aggregated output
   *    {
   *      "key" : "A",
   *      "values" : ["Apple", "Adam"],
   *      "runningCount" : 2
   *    }
   *  The above JSON is stored in internal topic. The above JSON represents an aggregator.
   */
  private static void exploreAggregate(KGroupedStream<String, String> groupedStream) {
    Initializer<AlphabetWordAggregate> initializer = AlphabetWordAggregate::new;
    Aggregator<String, String, AlphabetWordAggregate> aggregator = (key, value, aggregate) -> aggregate.updateNewEvents(key, value);
    Materialized<String, AlphabetWordAggregate, KeyValueStore<Bytes, byte[]>> materialized = Materialized.as("aggregated-alphabet-state-store");
    materialized  = materialized.withKeySerde(Serdes.String()).withValueSerde(SerdesFactory.getSerdes(AlphabetWordAggregate.class));
    KTable<String, AlphabetWordAggregate> countByAlphabet = groupedStream.aggregate(initializer, aggregator, materialized);
    countByAlphabet.toStream().print(Printed.<String, AlphabetWordAggregate>toSysOut().withLabel("aggregate-count-per-alphabet"));
  }
}
