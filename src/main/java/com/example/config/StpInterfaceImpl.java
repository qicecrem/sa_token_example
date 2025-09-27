package com.example.config;

import cn.dev33.satoken.stp.StpInterface;
import com.example.entity.User;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {
    @Autowired
    private UserService userService;

    /**
     * 返回指定用户的角色列表（框架会自动调用此方法验证 @SaCheckRole）
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        // loginId 是登录时传入的用户唯一标识（如用户 ID）
        Long userId = Long.parseLong(loginId.toString());
        User user = userService.getById(userId); // 从数据库查询用户

        if (user != null && user.getRole() != null) {
            return user.getRole();
        }
        return List.of();
    }

    /**
     * 返回指定用户的权限列表（暂时不用可返回空）
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return new ArrayList<>();
    }
}
