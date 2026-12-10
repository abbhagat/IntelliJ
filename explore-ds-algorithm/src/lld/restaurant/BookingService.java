package lld.restaurant;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class BookingService {

  private final Reservation reservation;
  private final Map<String, Lock> locks;  // One lock for each table

  public BookingService(Reservation reservation) {
    this.reservation = reservation;
    this.locks       = new ConcurrentHashMap<>();
  }

  public Booking book(Table table, String customer, LocalDateTime startTime, LocalDateTime endTime) {
    String key = String.join("_", table.tableId(), startTime.toString(), endTime.toString());
    Lock lock  = locks.computeIfAbsent(key, value -> new ReentrantLock());
    lock.lock();  // The code below this will not execute for same Table booking because lock is acquired by another Thread
    try {
      for (Booking booking : reservation.getReservations()) {
        if (booking.table().tableId().equals(table.tableId()) && overlap(booking, startTime, endTime)) {
          System.out.println("Table already booked");
        }
      }
      String bookingId = UUID.randomUUID().toString();
      Booking booking  = new Booking(bookingId, table, customer,  startTime, endTime);
      this.reservation.save(booking);
      return booking;
    } finally {
      lock.unlock();
    }
  }

  private boolean overlap(Booking booking, LocalDateTime startTime, LocalDateTime endTime) {
    LocalDateTime reservedStartTime = booking.startTime();
    LocalDateTime reservedEndTime   = booking.endTime();
    return startTime.isBefore(reservedEndTime) && endTime.isAfter(reservedStartTime);
  }

  public boolean cancelBooking(Booking booking) {
    return this.reservation.cancel(booking);
  }
}
