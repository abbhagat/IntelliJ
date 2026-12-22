package com.kafka.streams.order.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kafka.streams.order.model.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.streams.kstream.Windowed;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static com.kafka.streams.order.model.OrderType.GENERAL;
import static com.kafka.streams.order.model.OrderType.RESTAURANT;

@Slf4j
public class Util {

  private Util() {
    // private constructor to prevent instantiation
  }

  public static final String BROKER_LIST  = "localhost:9092,localhost:9094,localhost:9096";
  public static final String LATEST       = "latest";
  public static final String EARLIEST     = "earliest";
  public static ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule()).configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

  public static List<Store> getStoresList() {
    Address address1 = new Address("1234 Street 1 ", "", "City1", "State1", "12345");
    Address address2 = new Address("1234 Street 2 ", "", "City2", "State2", "541321");
    Store store1     = new Store("store_1234", address1, "1234567890");
    Store store2     = new Store("store_4567", address2, "0987654321");
    return List.of(store1, store2);
  }

  public static List<Order> buildOrdersForGracePeriod() {
    List<OrderLineItem> generalOrderItems = List.of(
                                                       new OrderLineItem("Bananas", 2, new BigDecimal("2.00")),
                                                       new OrderLineItem("Iphone Charger", 1, new BigDecimal("25.00"))
                                                   );
    List<OrderLineItem> restaurantOrderItems = List.of(
                                                        new OrderLineItem("Pizza", 2, new BigDecimal("12.00")),
                                                        new OrderLineItem("Coffee", 1, new BigDecimal("3.00"))
                                                      );
    Order order1 = new Order(123, "store_99", new BigDecimal("27.00"), RESTAURANT, generalOrderItems,    LocalDateTime.parse("2023-01-06T18:50:21"));
    Order order2 = new Order(543, "store_99", new BigDecimal("15.00"), RESTAURANT, restaurantOrderItems, LocalDateTime.parse("2023-01-06T18:50:21"));
    Order order3 = new Order(543, "store_99", new BigDecimal("15.00"), RESTAURANT, restaurantOrderItems, LocalDateTime.parse("2023-01-06T18:50:22"));
    return List.of(order1, order2, order3);
  }

  public static List<Order> buildOrders() {
    List<OrderLineItem> generalOrderItems = List.of(
                                                       new OrderLineItem("Bananas", 2, new BigDecimal("2.00")),
                                                       new OrderLineItem("Iphone Charger", 1, new BigDecimal("25.00"))
                                                   );

    List<OrderLineItem> restaurantOrderItems = List.of(
                                                          new OrderLineItem("Pizza",  2, new BigDecimal("12.00")),
                                                          new OrderLineItem("Coffee", 1, new BigDecimal("3.00"))
                                                      );

    //LocalDateTime.now(ZoneId.of("UTC"))
    Order order1 = new Order(12345, "store_1234", new BigDecimal("27.00"), GENERAL,    generalOrderItems,    LocalDateTime.now());
    Order order2 = new Order(54321, "store_1234", new BigDecimal("15.00"), RESTAURANT, restaurantOrderItems, LocalDateTime.now());
    Order order3 = new Order(12345, "store_4567", new BigDecimal("27.00"), GENERAL,    generalOrderItems,    LocalDateTime.now());
    Order order4 = new Order(12345, "store_4567", new BigDecimal("27.00"), RESTAURANT, restaurantOrderItems, LocalDateTime.now());
    return List.of(order1, order2, order3, order4);
  }

  public static void printLocalDateTimes(Windowed<String> key, Long value) {
    Instant startTime = key.window().startTime();
    Instant endTime   = key.window().endTime();
    LocalDateTime startLDT = LocalDateTime.ofInstant(startTime, ZoneId.of(ZoneId.SHORT_IDS.get("CST")));
    LocalDateTime endLDT   = LocalDateTime.ofInstant(endTime,   ZoneId.of(ZoneId.SHORT_IDS.get("CST")));
    log.info("startLDT : {} , endLDT : {}, Count : {}", startLDT, endLDT, value);
  }
}
