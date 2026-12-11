package lld.parkinglot;

import java.util.concurrent.TimeUnit;
import static java.lang.Long.max;

public class BikeFeeStrategy implements FeeStrategy {

  @Override
  public double calculate(long parkDuration) {
    long hours = TimeUnit.MILLISECONDS.toHours(parkDuration);
    return max(1, hours) * 50;
  }
}
