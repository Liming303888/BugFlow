package com.bugflow.bugflowserver.service;

import com.bugflow.bugflowserver.entity.User;
import com.bugflow.bugflowserver.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ){

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

    }

    // 查询所有用户
    public List<User> findAll(){

        return userRepository.findAll();

    }

    // 保存用户
    public User save(User user){

        User oldUser = userRepository.findByUsername(user.getUsername());

        if(oldUser != null){

            return null;

        }

        if(user.getRole()==null){

            user.setRole("测试人员");

        }

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);

    }

    // 用户登录
    public User login(String username, String password){

        User user = userRepository.findByUsername(username);

        if(user != null && passwordEncoder.matches(password, user.getPassword())){

            return user;

        }

        return null;
    }
}