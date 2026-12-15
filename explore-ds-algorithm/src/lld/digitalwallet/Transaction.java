package lld.digitalwallet;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

@Getter
@ToString
public class Transaction {

  private final String transId;
  private final String idempotencyKey;
  private final double amount;
  private final long timestamp;
  private final TransactionType transactionType;
  @Setter
  private TransactionStatus transactionStatus;

  public Transaction(String idempotencyKey, TransactionType transactionType, double amount) {
    this.transId           = UUID.randomUUID().toString();
    this.idempotencyKey    = idempotencyKey;
    this.transactionType   = transactionType;
    this.amount            = amount;
    this.transactionStatus = TransactionStatus.PENDING;
    this.timestamp         = System.currentTimeMillis();
  }
}
