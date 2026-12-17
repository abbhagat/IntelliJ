package lld.notificationsystem;

class WhatsApp implements NotificationChannel {
  @Override
  public boolean send(Notification notification) {
    System.out.println("Sending Whatsapp to " + notification.getUserId());
    return true;
  }
}
