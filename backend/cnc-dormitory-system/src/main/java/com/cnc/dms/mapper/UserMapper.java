package com.cnc.dms.mapper;

import com.cnc.dms.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    User findById(@Param("userid") String userid);

    List<User> findAll(@Param("userid") String userid,
                       @Param("offset") Integer offset,
                       @Param("limit") Integer limit);

    Long countAll(@Param("userid") String userid);

    int insert(User user);

    int updateUser(User user);

    int deleteById(@Param("userid") String userid);
}
