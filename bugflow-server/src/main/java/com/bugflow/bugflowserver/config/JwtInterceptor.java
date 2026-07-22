package com.bugflow.bugflowserver.config;

import com.bugflow.bugflowserver.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil){

        this.jwtUtil = jwtUtil;

    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ){

        String token =
                request.getHeader("token");

        // 没有token
        if(token == null){

            response.setStatus(401);

            return false;

        }

        // token无效
        if(!jwtUtil.validateToken(token)){

            response.setStatus(401);

            return false;

        }

        return true;

    }

}