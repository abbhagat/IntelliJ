package lld.notificationsystem;

class Sms implements NotificationChannel {

  @Override
  public boolean send(Notification notification) {
    System.out.println("Sending SMS to " + notification.getUserId());
    return true;
  }
}
