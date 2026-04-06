package com.example.aoa.exception;

import com.example.aoa.enums.ResultEnum;
import lombok.Getter;

@Getter
public class ServiceException extends RuntimeException {
    private final String code;
    private final String msg;

    public ServiceException(String code, String msg) {
        super(msg); // 让父类 RuntimeException 的 getMessage() 也可用
        this.code = code;
        this.msg = msg;
    }

    public ServiceException(String msg) {
        super(msg);
        this.code = ResultEnum.FAIL.getCode();
        this.msg = msg;
    }

    public ServiceException(ResultEnum resultEnum) {
        super(resultEnum.getMessage());
        this.code = resultEnum.getCode();
        this.msg = resultEnum.getMessage();
    }

    public ServiceException(ResultEnum resultEnum, String msg) {
        super(msg);
        this.code = resultEnum.getCode();
        this.msg = msg;
    }
}
