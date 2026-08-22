package com.cnc.dms.service.impl;

import com.cnc.dms.dto.LoginRequest;
import com.cnc.dms.dto.LoginResponse;
import com.cnc.dms.dto.PageResponse;
import com.cnc.dms.entity.User;
import com.cnc.dms.mapper.UserMapper;
import com.cnc.dms.service.UserService;
import com.cnc.dms.util.JwtUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request == null || request.getUserid() == null || request.getUserid().isBlank()) {
            return LoginResponse.fail("ユーザーIDは必須です");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            return LoginResponse.fail("パスワードは必須です");
        }

        User user = userMapper.findById(request.getUserid());
        if (user == null || !user.getPassword().equals(request.getPassword())) {
            return LoginResponse.fail("ユーザーIDまたはパスワードが間違っています");
        }
        if (user.getEnabled() != null && !user.getEnabled()) {
            return LoginResponse.fail("このアカウントは無効になっています");
        }

        String token = jwtUtil.generateToken(user.getUserid());
        return LoginResponse.ok(token, user.getUserName());
    }

    @Override
    public PageResponse<User> listUsers(String userid, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<User> list = userMapper.findAll(userid, offset, pageSize);
        long total = userMapper.countAll(userid);
        int totalPage = (int) Math.ceil((double) total / pageSize);
        return PageResponse.<User>builder()
                .pageNum(pageNum)
                .pageSize(pageSize)
                .total(total)
                .totalPage(totalPage)
                .list(list)
                .build();
    }

    @Override
    public User findById(String userid) {
        return userMapper.findById(userid);
    }

    @Override
    public int createUser(User user) {
        return userMapper.insert(user);
    }

    @Override
    public int updateUser(User user) {
        return userMapper.updateUser(user);
    }

    @Override
    public int deleteUser(String userid) {
        return userMapper.deleteById(userid);
    }

    @Override
    public String getUserNameByUserId(String userid) {
        User user = userMapper.findById(userid);
        return user != null ? user.getUserName() : null;
    }
}