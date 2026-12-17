package lld.notificationsystem;

public class NotificationSystem {

  public static void main(String[] args) {

    Notification notification = new Notification("1", "abhinawb", "Email Notification");

    NotificationChannel emailChannel1       = new Email();
    NotificationChannel emailChannel2       = new Email();
    NotificationChannel smsChannel          = new Sms();
    NotificationChannel pushChannel         = new Push();
    NotificationChannel whatsAppChannel     = new WhatsApp();

    NotificationService notificationService = new NotificationService(5);

    RetryHandler retryHandler = new RetryHandler();
    try {
      notificationService.sendAsync(notification, whatsAppChannel, NotificationType.WHATSAPP);
      notificationService.sendAsync(notification, pushChannel,     NotificationType.PUSH);
      notificationService.sendAsync(notification, smsChannel,      NotificationType.SMS);
      notificationService.sendAsync(notification, emailChannel1,   NotificationType.EMAIL);
      notificationService.sendAsync(notification, emailChannel2,   NotificationType.EMAIL);
    } catch (Exception e) {
      retryHandler.retry(notification, emailChannel1);
    }
    notificationService.getExecutorService().shutdown();
  }
}
