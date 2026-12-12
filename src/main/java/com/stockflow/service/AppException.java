package com.stockflow.service; public class AppException extends RuntimeException {private final int status;public AppException(int s,String m){super(m);status=s;}public int status(){return status;}}
