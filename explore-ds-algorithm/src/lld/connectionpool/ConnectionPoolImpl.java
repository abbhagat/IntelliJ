package lld.connectionpool;

import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ConnectionPoolImpl {

  public static void main(String[] args) throws SQLException, InterruptedException {
    ConnectionPool connectionPool   = new ConnectionPool(5);
    ExecutorService executorService = Executors.newFixedThreadPool(10);
    try {
      for (int i = 1; i <= 10; i++) {
        Runnable task = new Worker(connectionPool, i);
        executorService.submit(task);
      }
    } finally {
      executorService.shutdown();
      if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
        System.out.println("Workers did not terminate in 10 seconds");
        executorService.shutdownNow();
        if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
          System.out.println("Workers are still running");
        }
      }
      connectionPool.stop();
    }
  }
}