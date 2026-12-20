package com.kafka.streams.order.model;

import java.math.BigDecimal;

public record TotalRevenue(String locationId, Integer runningOrderCount, BigDecimal runningRevenue) {

  public TotalRevenue() {
    this("", 0, BigDecimal.ZERO);
  }

  public TotalRevenue calculateTotalRevenue(String locationId, Order order) {
    int newOrderCount     = this.runningOrderCount + 1;
    BigDecimal newRevenue = this.runningRevenue.add(order.totalAmount());
    return new TotalRevenue(locationId, newOrderCount, newRevenue);
  }

  @Override
  public String toString() {
    return "TotalRevenue { " + "locationId='" + locationId + '\'' + ", runningOrderCount=" + runningOrderCount + ", runningRevenue=" + runningRevenue + '}';
  }
}
