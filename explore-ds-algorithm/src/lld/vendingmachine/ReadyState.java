package lld.vendingmachine;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ReadyState implements State {

  private final VendingMachine vendingMachine;

  @Override
  public void insertCoin(Coin coin) {
    vendingMachine.addBalance(coin.getValue());
    if (vendingMachine.hasEnoughMoney()) {
      vendingMachine.setState(new DispenseState(vendingMachine));
    }
  }

  @Override
  public void selectProduct(Product product) {}

  @Override
  public void dispenseProduct() {}

  @Override
  public void cancelProduct() {
    vendingMachine.refund();
    vendingMachine.setState(new IdleState(vendingMachine));
  }
}
