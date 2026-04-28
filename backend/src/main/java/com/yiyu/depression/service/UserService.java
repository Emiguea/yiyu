package com.yiyu.depression.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiyu.depression.dto.LoginDTO;
import com.yiyu.depression.dto.RegisterDTO;
import com.yiyu.depression.entity.User;
import com.yiyu.depression.vo.LoginVO;

public interface UserService extends IService<User> {
    
    LoginVO login(LoginDTO loginDTO);
    
    void register(RegisterDTO registerDTO);
    
    User getByUsername(String username);
    
    User getCurrentUser();
    
    User updateUserInfo(User user);
}
