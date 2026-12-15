package lld.atm;

public class ATM {

  private final BankService bankService;
  private Card card;
  private Account account;
  private ATMState state = ATMState.IDLE;

  public ATM(BankService bankService) {
    this.bankService = bankService;
  }

  public void insertCard(Card card) {
    if (state != ATMState.IDLE) {
      throw new IllegalStateException("ATM is busy");
    }
    this.card  = card;
    this.state = ATMState.CARD_INSERTED;
    System.out.println("Card Inserted");
  }

  public boolean enterPin(int pin) {
    if (state != ATMState.CARD_INSERTED) {
      throw new IllegalStateException("Insert card first");
    }
    if (!card.validatePin(pin)) {
      System.out.println("Invalid PIN");
      return false;
    }
    String cardNumber = card.cardNumber();
    account = bankService.getAccount(cardNumber);
    if (account == null) {
      System.out.println("Account not found");
      return false;
    }
    state = ATMState.AUTHENTICATED;
    System.out.println("Authentication successful");
    return true;
  }

  public double checkBalance() {
    validateAuthentication();
    return account.getBalance();
  }

  public void deposit(double amount) {
    validateAuthentication();
    account.deposit(amount);
    System.out.println("Deposited: " + amount);
  }

  public void withdraw(double amount) {
    validateAuthentication();
    if (!account.withdraw(amount)) {
      System.out.println("Insufficient balance");
      return;
    }
    System.out.println("Cash dispensed: " + amount);
  }

  public void ejectCard() {
    if (state == ATMState.IDLE) {
      return;
    }
    card    = null;
    account = null;
    state   = ATMState.IDLE;
    System.out.println("Card ejected");
  }

  private void validateAuthentication() {
    if (state != ATMState.AUTHENTICATED) {
      throw new IllegalStateException("Please authenticate first");
    }
  }
}
