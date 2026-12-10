package lld.threadpool;

public interface IThreadPool {
  void addTask(Runnable task);
  void awaitTaskCompletion();
  void stop();
}
