package com.bugflow.bugflowserver.entity;
//登录返回结果，json返回（测试

public class LoginResult {

    private Integer code;

    private String message;

    private String username;

    private String role;

    private String token;

    public LoginResult(
            int code,
            String message,
            String username,
            String role,
            String token
    ){

        this.code = code;
        this.message = message;
        this.username = username;
        this.role = role;
        this.token = token;

    }

    public Integer getCode(){
        return code;
    }

    public String getMessage(){
        return message;
    }

    public String getUsername(){
        return username;
    }

    public String getRole(){
        return role;
    }

    public String getToken(){

        return token;

    }

    public void setToken(String token){

        this.token = token;

    }
}