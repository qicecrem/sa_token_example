package com.example.mapper;

import com.example.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserRoleMapper {
    void saveBatch(List<UserRole> roleList);
    List<UserRole> selectByUserId(Long id);

    void addRole(Long id, String role);

    void removeRole(Long id, String role);
}
