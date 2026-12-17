package lld.blockingqueue;

interface IBlockingQueue<E> {
  void put(E e) throws InterruptedException;
  E get() throws InterruptedException;
}
