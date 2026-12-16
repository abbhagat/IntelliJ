package lld.threadpool;

import lombok.AllArgsConstructor;
import java.util.concurrent.BlockingQueue;

@AllArgsConstructor
class Worker extends Thread {

  private final BlockingQueue<Runnable> queue;

  @Override
  public void run() {
    while (!Thread.currentThread().isInterrupted()) {
      try {
        Runnable task = queue.take();
        task.run();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }
}
