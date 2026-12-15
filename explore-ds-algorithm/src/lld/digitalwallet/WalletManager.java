package lld.digitalwallet;

import lombok.RequiredArgsConstructor;
import java.util.Map;

@RequiredArgsConstructor
public class WalletManager {

  private final Map<String, Wallet> walletMap;

  public Wallet createWallet(String id) {
    return walletMap.computeIfAbsent(id, wallet -> new Wallet(id));
  }

  public Wallet getWallet(String id) {
    Wallet wallet = walletMap.get(id);
    if (wallet == null) {
      throw new IllegalArgumentException("Wallet not found");
    }
    return wallet;
  }
}
