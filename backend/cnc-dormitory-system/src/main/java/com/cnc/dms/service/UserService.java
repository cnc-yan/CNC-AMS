package com.cnc.dms.service;

import com.cnc.dms.dto.LoginRequest;
import com.cnc.dms.dto.LoginResponse;
import com.cnc.dms.dto.PageResponse;
import com.cnc.dms.entity.User;

public interface UserService {
    LoginResponse login(LoginRequest request);

    PageResponse<User> listUsers(String userid, int pageNum, int pageSize);

    User findById(String userid);

    int createUser(User user);

    int updateUser(User user);

    int deleteUser(String userid);

    String getUserNameByUserId(String userId);
}