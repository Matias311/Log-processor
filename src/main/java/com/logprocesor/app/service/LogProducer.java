package com.logprocesor.app.service;

public class LogProducer implements Runnable {

  private String pathName;

  public LogProducer(String pathName) {
    this.pathName = pathName;
  }

  @Override
  public void run() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'run'");
  }
}
