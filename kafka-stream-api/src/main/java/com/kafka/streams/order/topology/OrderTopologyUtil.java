package com.kafka.streams.order.topology;

import com.kafka.streams.order.model.*;
import com.kafka.streams.order.serdes.SerdesFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.KeyValueStore;
import org.apache.kafka.streams.state.WindowStore;

import java.math.BigDecimal;
import java.time.Duration;
import static com.kafka.streams.order.util.Util.printLocalDateTimes;

@Slf4j
public class OrderTopologyUtil {

  private static final Initializer<TotalRevenue> TOTAL_REVENUE_INITIALIZER;
  private static final Aggregator<String, Order, TotalRevenue> TOTAL_REVENUE_AGGREGATOR;
  private static final ValueJoiner<TotalRevenue, Store, TotalRevenueWithAddress> TOTAL_REVENUE_WITH_ADDRESS_VALUE_JOINER;
  public static final ValueMapper<Order, Revenue> REVENUE_VALUE_MAPPER;

  static {
    TOTAL_REVENUE_INITIALIZER               = TotalRevenue::new;
    TOTAL_REVENUE_AGGREGATOR                = (key, value, totalRevenue) -> totalRevenue.calculateTotalRevenue(key, value);
    TOTAL_REVENUE_WITH_ADDRESS_VALUE_JOINER = TotalRevenueWithAddress::new;
    REVENUE_VALUE_MAPPER                    = order -> new Revenue(order.locationId(), order.totalAmount());
  }

  private OrderTopologyUtil() {
    // private constructor to prevent instantiation
  }

  public static void publishRevenueToTopic(KStream<String, Order> orderStream, String topicName) {
    orderStream.mapValues((readOnlyKey, order) -> REVENUE_VALUE_MAPPER.apply(order))
               .to("general-orders", Produced.with(Serdes.String(), SerdesFactory.getSerdes(Revenue.class)));
  }

  public static void aggregateOrderCount(KStream<String, Order> orderStream, String stateStore) {
    KTable<String, Long> orderKTable = orderStream.selectKey((key, value) -> value.locationId())
                                                  .groupByKey(Grouped.with(Serdes.String(), SerdesFactory.getSerdes(Order.class)))
                                                  .count(Named.as(stateStore), Materialized.as(stateStore));
    // Named.as(stateStore) This assigns a logical name to the aggregation operation, and Materialized.as(stateStore) is used to specify the state store name for the KTable.
    orderKTable.toStream().print(Printed.<String, Long>toSysOut().withLabel(stateStore));
  }

  public static void aggregateOrdersCountByTimeWindows(KStream<String, Order> orderStream, String stateStore) {
    Duration windowSize     = Duration.ofSeconds(15);
    TimeWindows timeWindows = TimeWindows.ofSizeWithNoGrace(windowSize);
    KGroupedStream<String, Order> kGroupedStream = orderStream.selectKey((key, value) -> value.locationId())
                                                              .groupByKey(Grouped.with(Serdes.String(), SerdesFactory.getSerdes(Order.class)));
    TimeWindowedKStream<String, Order> timeWindowedKStream = kGroupedStream.windowedBy(timeWindows);
    KTable<Windowed<String>, Long>     ordersCountPerStore = timeWindowedKStream.count(Named.as(stateStore), Materialized.as(stateStore))
                                                                                .suppress(Suppressed.untilWindowCloses(Suppressed.BufferConfig.unbounded().shutDownWhenFull()));
    ordersCountPerStore
        .toStream()
        .peek((key, value) -> {
          log.info("State Store Name : {}, key : {} , value : {} ", stateStore, key, value);
          printLocalDateTimes(key, value);
        })
        .print(Printed.<Windowed<String>, Long>toSysOut().withLabel(stateStore));
  }

  public static void aggregateOrderByRevenue(KStream<String, Order> orderStream, String stateStore, KTable<String, Store> storeKTable) {
    Materialized<String, TotalRevenue, KeyValueStore<Bytes, byte[]>> MATERIALIZED = Materialized.<String, TotalRevenue, KeyValueStore<Bytes, byte[]>>as(stateStore).withKeySerde(Serdes.String()).withValueSerde(SerdesFactory.getSerdes(TotalRevenue.class));
    KTable<String, TotalRevenue> orderKTable = orderStream.map((key, value) -> KeyValue.pair(value.locationId(), value))
                                                          .groupByKey(Grouped.with(Serdes.String(), SerdesFactory.getSerdes(Order.class)))
                                                          .aggregate(TOTAL_REVENUE_INITIALIZER, TOTAL_REVENUE_AGGREGATOR, MATERIALIZED);
    orderKTable.toStream().print(Printed.<String, TotalRevenue>toSysOut().withLabel(stateStore));

    // KTable to KTable Join
    KTable<String, TotalRevenueWithAddress> totalRevenueWithAddressKTable = orderKTable.join(storeKTable, TOTAL_REVENUE_WITH_ADDRESS_VALUE_JOINER);
    totalRevenueWithAddressKTable.toStream().print(Printed.<String, TotalRevenueWithAddress>toSysOut().withLabel(stateStore + "-with-address"));
  }

  public static void aggregateOrderByRevenueByTimeWindow(KStream<String, Order> orderStream, String stateStore) {
    Duration windowSize     = Duration.ofSeconds(15);
    TimeWindows timeWindows = TimeWindows.ofSizeWithNoGrace(windowSize);
    Materialized<String, TotalRevenue, WindowStore<Bytes, byte[]>> MATERIALIZED = Materialized.<String, TotalRevenue, WindowStore<Bytes, byte[]>>as(stateStore).withKeySerde(Serdes.String()).withValueSerde(SerdesFactory.getSerdes(TotalRevenue.class));
    KGroupedStream<String, Order> kGroupedStream = orderStream.map((key, value) -> KeyValue.pair(value.locationId(), value))
                                                              .groupByKey(Grouped.with(Serdes.String(), SerdesFactory.getSerdes(Order.class)));
    TimeWindowedKStream<String, Order> timeWindowedKStream = kGroupedStream.windowedBy(timeWindows);
    KTable<Windowed<String>, TotalRevenue> orderKTable = timeWindowedKStream
                                                            .aggregate(TOTAL_REVENUE_INITIALIZER, TOTAL_REVENUE_AGGREGATOR, MATERIALIZED)
                                                            .suppress(Suppressed.untilWindowCloses(Suppressed.BufferConfig.unbounded().shutDownWhenFull()));
    orderKTable.toStream().print(Printed.<Windowed<String>, TotalRevenue>toSysOut().withLabel(stateStore));
    orderKTable
        .toStream()
        .peek((key, value) -> log.info("State Store Name : {}, key : {} , value : {} ", stateStore, key, value))
        .print(Printed.<Windowed<String>, TotalRevenue>toSysOut().withLabel(stateStore));
  }
}
