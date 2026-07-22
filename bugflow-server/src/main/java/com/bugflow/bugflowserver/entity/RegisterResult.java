package com.bugflow.bugflowserver.entity;//注册返回结果

public class RegisterResult {

    private Integer code;

    private String message;

    public RegisterResult(Integer code,String message){

        this.code = code;
        this.message = message;

    }

    public Integer getCode(){

        return code;

    }

    public String getMessage(){

        return message;

    }

}