package lld.notificationsystem;

class Email implements NotificationChannel {

  @Override
  public boolean send(Notification notification) {
    System.out.println("Sending Email to " + notification.getUserId());
    return true; // simulate success
  }
}
