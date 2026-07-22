package com.bugflow.bugflowserver.controller;

import com.bugflow.bugflowserver.entity.LoginResult;
import com.bugflow.bugflowserver.entity.RegisterResult;
import com.bugflow.bugflowserver.entity.User;
import com.bugflow.bugflowserver.service.UserService;
import com.bugflow.bugflowserver.utils.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController//类注解
@RequestMapping("/users")
public class UserController {

    private final UserService userService;//依赖注入

    private final JwtUtil jwtUtil;

    public UserController(
            UserService userService,
            JwtUtil jwtUtil
    ){

        this.userService = userService;

        this.jwtUtil = jwtUtil;

    }

    // 查询所有用户
    @GetMapping
    public List<User> getUsers(){

        return userService.findAll();

    }

    // 注册用户
    @PostMapping("/add")
    public RegisterResult addUser(
            @RequestBody User user
    ){

        User result = userService.save(user);

        if(result == null){

            return new RegisterResult(
                    400,
                    "用户名已存在"
            );

        }

        return new RegisterResult(
                200,
                "注册成功"
        );

    }

    // 登录
    @PostMapping("/login")
    public LoginResult login(
            @RequestBody User user
    ){

        User result = userService.login(
                user.getUsername(),
                user.getPassword()
        );

        // 登录成功
        if(result != null){

            String token =
                    jwtUtil.generateToken(
                            result.getUsername(),
                            result.getRole()
                    );

            return new LoginResult(
                    200,
                    "登录成功",
                    result.getUsername(),
                    result.getRole(),
                    token
            );

        }

        // 登录失败
        return new LoginResult(
                400,
                "账号或密码错误",
                null,
                null,
                null
        );

    }

}