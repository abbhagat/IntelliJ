package lld.notificationsystem;

class Push implements NotificationChannel {

  @Override
  public boolean send(Notification notification) {
    System.out.println("Sending Push notification " + notification.getUserId());
    return true;
  }
}
