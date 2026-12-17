package lld.connectionpool;

import lombok.AllArgsConstructor;
import java.sql.Connection;

@AllArgsConstructor
public class Worker implements Runnable {

  private final ConnectionPool connectionPool;
  private final int threadId;

  @SuppressWarnings("BusyWait")
  @Override
  public void run() {
    while (!Thread.currentThread().isInterrupted()) {
      try {
        String currentThread = Thread.currentThread().getName();
        System.out.println(currentThread + " trying to get connection...");
        Connection connection = connectionPool.get();  // blocks if none available
        System.out.println(currentThread + " acquired connection: " + connection);
        // Simulate DB work
        Thread.sleep(1000);
        connectionPool.put(connection);   // return the connection back to thread pool
        System.out.println("Thread - " + threadId + " returned connection");
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }
}
