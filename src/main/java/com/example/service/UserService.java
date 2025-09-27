package com.example.service;

import com.example.entity.User;
import com.example.entity.UserRole;
import com.example.mapper.UserMapper;
import com.example.mapper.UserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class UserService {
    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private UserMapper userMapper;
    public void register(User user) {
        // 步骤1：先保存用户，获取数据库自增的id
        userMapper.save(user);  // 保存后，user.getId() 会被赋值（需配合MyBatis配置）

        // 步骤2：基于用户id构建角色列表
        List<UserRole> roleList = new ArrayList<>();
        for (String roleStr : user.getRole()) {
            UserRole userRole = new UserRole();
            userRole.setRole(roleStr);
            userRole.setUserId(user.getId());  // 此时userId已非null
            roleList.add(userRole);
        }

        // 步骤3：保存角色关联（此时roleList中的userId有效）
        userRoleMapper.saveBatch(roleList);
    }

    public User login(String username, String password) {
        User user= userMapper.getByName(username);
        if(password.equals(user.getPassword())){
            return user;
        }
        return null;
    }

    public User getById(Long userId) {
        User user=userMapper.getById(userId);
        List<UserRole> list=userRoleMapper.selectByUserId(userId);
        List<String> roleList=new ArrayList<>();
        for(UserRole userRole: list){
            String role=userRole.getRole();
            roleList.add(role);
        }
        user.setRole(roleList);
        return user;
    }

    public Object list() {
       List<User> list=userMapper.list();
       for(User user:list){
          List<UserRole>  userRoleList=userRoleMapper.selectByUserId(user.getId());
          List<String> roleList=new ArrayList<>();
          for(UserRole userRole:userRoleList){
              String role=userRole.getRole();
              roleList.add(role);
          }
          user.setRole(roleList);
       }
        return list;
    }

    public void addRole(Long id, String role) {
        userRoleMapper.addRole(id,role);
    }

    public void removeRole(Long id, String role) {
        userRoleMapper.removeRole(id,role);
    }
}
