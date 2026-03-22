package com.taskmanager.api.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class TaskManagerException extends RuntimeException {

    private final int errorCode;
    private final String errorMessage;

    public TaskManagerException(String errorMessage) {
        super(errorMessage);
        this.errorCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        this.errorMessage = errorMessage;
    }

    public TaskManagerException(int errorCode, String errorMessage) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public TaskManagerException(HttpStatus status, String errorMessage) {
        super(errorMessage);
        this.errorCode = status.value();
        this.errorMessage = errorMessage;
    }
}
