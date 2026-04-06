package com.example.aoa.enums;

import lombok.Getter;

@Getter
public enum ResultEnum {
    /*执行成功*/
    OK("200","执行成功"),
    /*执行失败*/
    FAIL("300", "执行失败"),
    /*参数错误*/
    PARAM_ERROR("400", "参数错误"),
    /*用户未登录*/
    ERROR_UN_LOGIN("500", "用户未登录"),
    /*用户未授权*/
    ERROR_UN_AUTHORIZED("600", "用户未授权"),
    /*token错误*/
    ERROR_TOKEN("601", "token错误"),
    /*新增失败*/
    ERROR_INSERT("501", "新增失败"),
    /*删除失败*/
    ERROR_DELETE("502", "删除失败"),
    /*修改失败*/
    ERROR_UPDATE("503", "修改失败"),
    /*查询失败*/
    ERROR_DATA_NOT_FOUND("504", "查询失败"),
    /*文件上传错误*/
    ERROR_FILE_UPLOAD("505", "文件上传错误"),
    /*未知错误*/
    ERROR_UN_KNOW("900", "未知错误");

    //公开外部可以访问的getter
    private final String code;

    private final String message;

    ResultEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
