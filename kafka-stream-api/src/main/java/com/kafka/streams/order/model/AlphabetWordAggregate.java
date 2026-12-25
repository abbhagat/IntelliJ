package com.kafka.streams.order.model;

import lombok.extern.slf4j.Slf4j;
import java.util.HashSet;
import java.util.Set;

@Slf4j
public record AlphabetWordAggregate(String key, Set<String> valueSet, int runningCount) {

  public AlphabetWordAggregate() {
    this("", new HashSet<>(), 0);
  }

  public AlphabetWordAggregate updateNewEvents(String key, String value) {
    int newRunningCount = this.runningCount + 1;
    valueSet.add(value);
    return new AlphabetWordAggregate(key, valueSet, newRunningCount);
  }
}
