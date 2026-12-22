package com.kafka.streams.order.producer;

import lombok.extern.slf4j.Slf4j;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.kafka.streams.order.launcher.TopicUtil.GLOBAL_WORDS;
import static com.kafka.streams.order.launcher.TopicUtil.WORDS;
import static com.kafka.streams.order.producer.ProducerUtil.publishMessageSync;

@Slf4j
public class WordsProducer {

  private static final Map<String, List<String>> WORDS_MAP = new HashMap<>() {
    {
      put("KEY_A", Arrays.asList("Apple", "Alligator", "Ambulance"));
      put("KEY_B", Arrays.asList("Bus", "Baby"));
    }
  };

  public static void main(String[] args) {
    WORDS_MAP.forEach((key, words) -> words.forEach(word -> {
      log.info("Published the alphabet message ");
      publishMessageSync(WORDS, key, word);
      publishMessageSync(GLOBAL_WORDS, key, word);
    }));
  }
}
