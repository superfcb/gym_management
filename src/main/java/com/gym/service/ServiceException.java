package com.gym.service;

/**
 * 业务异常：用于把可读的中文错误提示传递给界面层。
 */
public class ServiceException extends Exception {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
