package com.logprocesor.app.util;


/** Checks data inputs. */
public final class ChecksData {

  /**
   * Verify is the string is null or is blank.
   *
   * @param s is the string to verify
   * @param m is the message to the exception
   * @throws IllegalArgumentException if s == null || s.isBlank
   */
  public static final void verifyString(String s, String m) {
    if (s == null || s.isBlank()) {
      throw new IllegalArgumentException(m);
    }
  }
}
