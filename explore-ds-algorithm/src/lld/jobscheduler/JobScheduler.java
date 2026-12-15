package lld.jobscheduler;

import java.util.Comparator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JobScheduler {

  private final PriorityQueue<Job> queue;
  private final Map<String, Job> runningJobs;
  private final ExecutorService executorService;
  private final Object lock;
  private volatile boolean shutdown;

  public JobScheduler() {
    this.queue           = new PriorityQueue<>(Comparator.comparingLong(Job::getExecuteAt)); // min heap so the job with the smaller executeAt gets higher priority.
    this.runningJobs     = new ConcurrentHashMap<>();
    this.executorService = Executors.newFixedThreadPool(5);
    this.lock            = new Object();
    this.shutdown        = false;
    Thread thread        = new Thread(this::processJobs);
    thread.start();
  }

  // Scheduler thread
  private void processJobs() {
    while (true) {
      Job job;
      synchronized (lock) {
        while (!shutdown && queue.isEmpty()) {
          try {
            lock.wait();
          } catch (InterruptedException e) {
            System.out.println(e.getMessage());
            return;
          }
        }
        if (shutdown && queue.isEmpty()) {
          executorService.shutdown();
          return;
        }
        job = queue.peek();
        assert job != null;
        long delay = job.getExecuteAt() - System.currentTimeMillis();
        if (delay > 0) {
          try {
            lock.wait(delay);
          } catch (InterruptedException e) {
            System.out.println(e.getMessage());
            return;
          }
          continue;
        }
        queue.poll();
        if (job.getStatus() == JobStatus.CANCELLED) {
          continue;
        }
        job.setStatus(JobStatus.RUNNING);
      }
      execute(job);
    }
  }

  // Schedule
  public void schedule(Job job) {
    synchronized (lock) {
      if (shutdown) {
        throw new IllegalStateException("Scheduler is shutdown");
      }
      if (runningJobs.containsKey(job.getId())) {
        throw new IllegalArgumentException("Job already exists");
      }
      runningJobs.put(job.getId(), job);
      queue.offer(job);
      lock.notifyAll();
    }
  }

  // Cancel
  public boolean cancel(String jobId) {
    synchronized (lock) {
      Job job = runningJobs.get(jobId);
      if (job == null || job.getStatus() != JobStatus.SCHEDULED) {
        return false;
      }
      queue.remove(job);
      lock.notifyAll();
      job.setStatus(JobStatus.CANCELLED);
      return true;
    }
  }

  // Reschedule
  public void reschedule(String jobId, long newExecuteAt) {
    synchronized (lock) {
      Job job = runningJobs.get(jobId);
      if (job == null || job.getStatus() != JobStatus.SCHEDULED) {
        return;
      }
      queue.remove(job);
      job.setExecuteAt(newExecuteAt);
      job.setStatus(JobStatus.SCHEDULED);
      queue.offer(job);
      lock.notifyAll();
    }
  }

  // Get status
  public JobStatus getStatus(String jobId) {
    synchronized (lock) {
      Job job = runningJobs.get(jobId);
      return job == null ? null : job.getStatus();
    }
  }

  // Execute job
  private void execute(Job job) {
    executorService.submit(() -> {
      try {
        Runnable task = job.getTask();
        task.run();
        synchronized (lock) {
          job.setStatus(JobStatus.COMPLETED);
        }
      } catch (Exception e) {
        retry(job);
      }
    });
  }

  // Retry failed job
  private void retry(Job job) {
    synchronized (lock) {
      if (job.getRetryCount() < job.getMaxRetry()) {
        job.incrementRetry();
        job.setExecuteAt(System.currentTimeMillis() + 1000);  // Retry after 1 second
        job.setStatus(JobStatus.SCHEDULED);
        queue.offer(job);
        lock.notifyAll();
      } else {
        job.setStatus(JobStatus.FAILED);
      }
    }
  }

  public void shutdown() {
    synchronized (lock) {
      shutdown = true;
      for (Job job : queue) {
        job.setStatus(JobStatus.CANCELLED);
      }
      queue.clear();
      lock.notifyAll();
    }
  }
}
