package lld.shoppingcart;

import lombok.AllArgsConstructor;
import java.util.List;

@AllArgsConstructor
public class CouponDiscount implements DiscountStrategy {

  private final List<Integer> coupons;

  @Override
  public double applyDiscount(double amount) {
    int discount = coupons.stream().mapToInt(Integer::intValue).sum();
    System.out.println("Discount : " + discount);
    return Math.max(0, amount - discount);
  }
}
