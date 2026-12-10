package interview;


import static java.lang.Integer.max;

// Given an array of 0 and 1’s only and an integer m. Print the size of maximum subarray containing only 1’s by changing at-most m 0’s to 1.
public class Main {

  // 0 0 1 1 0 1 1 1 1 0 0
  // Sliding Window approach
  private static int maxSizeSubArray(int[] a, int m) {
    int wL = 0, wR = 0, maxLength = 0, count = 0;
    while (wR < a.length) {
      if (count <= m) {
        count += a[wR] == 0 ? 1 : 0;
        wR++;
      }
      if (count > m) {
        count -= a[wL] == 0 ? 1 : 0;
        wL++;
      }
      if (maxLength < (wR - wL) && count <= m) {
        maxLength = wR - wL;
      }
    }
    return maxLength;
  }


  // You are given an array A of size N. An element A[i] in an array denotes how far in the right direction,
  // you can go from ith index in an array, in one step. Suppose there is an array of length 10, and A[2] = 4,
  // then if you are at index 2, you can go to either of 3rd, 4th, 5th or 6th indices in one step,
  // i.e farthest reachable point from ith index is (i + A[i])th index.
  // You can choose to land anywhere in between, of course.
  // Now you start from index 0 and you are given a target index “idx”.
  // What is the minimum number of steps to reach “idx” from 0th index?


  private static int minSteps(int[] a, int targetIdx) {
    int j = 0, steps = 0, curr;
    for (int i = 0; i < a.length; i++) {
      curr = i + a[i];
      if (curr <= targetIdx) {
        j = curr;
        steps++;
        if (j >= a.length) {
          return steps;
        }
      }
      i = Integer.max(curr, i + a[i]);
    }
    return steps + 1;
  }

  private static int minJumps(int[] a, int targetIdx) {
    int j = 0, current = 0, steps = 0;
    for (int i = 0; i < targetIdx; i++) {
      if (j < i) {
        j = current;
        steps++;
        if (j >= a.length) {
          return steps;
        }
      }
      current = max(current, i + a[i]);
    }
    return steps;
  }


  public static void main(String[] args) {
    System.out.println(minJumps(new int[]{3, 2, 3, 1, 1, 4, 4, 1, 1, 0}, 9));
    System.out.println(minJumps(new int[]{3, 2, 3, 1, 1, 4, 4, 1, 1, 0}, 2));
    System.out.println(minSteps(new int[]{3, 2, 3, 2, 1, 4, 4, 1, 1, 0}, 9));
    System.out.println(minSteps(new int[]{3, 2, 3, 2, 1, 4, 4, 1, 1, 0}, 2));
    System.out.println(minJumps(new int[]{1, 3, 5, 8, 9, 2, 6, 7, 6, 8, 9}, 10));
    System.out.println(minSteps(new int[]{1, 3, 5, 8, 9, 2, 6, 7, 6, 8, 9}, 10));
  }
}
