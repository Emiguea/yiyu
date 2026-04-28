package com.yiyu.depression.controller;

import cn.hutool.core.bean.BeanUtil;
import com.yiyu.depression.common.Result;
import com.yiyu.depression.dto.LoginDTO;
import com.yiyu.depression.dto.RegisterDTO;
import com.yiyu.depression.entity.User;
import com.yiyu.depression.service.UserService;
import com.yiyu.depression.vo.LoginVO;
import com.yiyu.depression.vo.UserVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = userService.login(loginDTO);
        return Result.success(loginVO);
    }

    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success();
    }

    @GetMapping("/info")
    @PreAuthorize("isAuthenticated()")
    public Result<UserVO> getUserInfo() {
        User user = userService.getCurrentUser();
        UserVO userVO = new UserVO();
        BeanUtil.copyProperties(user, userVO);
        return Result.success(userVO);
    }

    @PutMapping("/info")
    @PreAuthorize("isAuthenticated()")
    public Result<UserVO> updateUserInfo(@RequestBody User user) {
        User updated = userService.updateUserInfo(user);
        UserVO userVO = new UserVO();
        BeanUtil.copyProperties(updated, userVO);
        return Result.success(userVO);
    }
}
