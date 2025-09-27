package com.example.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.example.entity.User;
import com.example.result.Result;
import com.example.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/user")
@Tag(name = "(User)表控制层")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户注册")
    @PostMapping("register")
    public ResponseEntity<Result<Void>> register(@RequestBody User user) {
        // 注册用户，默认角色为普通用户
        userService.register(user);
        return Result.<Void>ok().toResponseEntity();
    }

    @Operation(summary = "用户登录")
    @PostMapping("login")
    public ResponseEntity<Result<String>> doLogin(@RequestBody User user) {
        // 1. 验证用户名密码（实际项目需查询数据库）
        User loginUser = userService.login(user.getUsername(), user.getPassword());
        if (loginUser == null) {
            return Result.<String>fail("用户名或密码错误").toResponseEntity();
        }
        // 2. 登录用户（生成 Token）
        StpUtil.login(loginUser.getId()); // 登录成功，此时已创建当前用户的会话
        // 4. 返回 Token 给客户端
        return Result.<String>ok(StpUtil.getTokenValue()).toResponseEntity();
    }

    @Operation(summary = "用户登出")
    @SaCheckLogin
    @PostMapping("logout")
    public ResponseEntity<Result<Void>> logout() {
        // 直接登出当前用户
        StpUtil.logout();
        return Result.<Void>ok().toResponseEntity();
    }

    @Operation(summary = "获取当前用户信息")
    @SaCheckLogin
    @GetMapping("info")
    public ResponseEntity<Result<User>> getUserInfo() {
        // 获取当前登录用户信息
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.getById(userId);
        // 敏感信息脱敏
        user.setPassword(null);
        return Result.<User>ok(user).toResponseEntity();
    }

    @Operation(summary = "检查当前用户角色")
    @SaCheckLogin
    @GetMapping("hasRole")
    public ResponseEntity<Result<Boolean>> hasRole(@RequestParam String role) {
        boolean hasRole = StpUtil.hasRole(role);
        return Result.<Boolean>ok(hasRole).toResponseEntity();
    }

    /**
     * 通过主键查询单条数据（仅管理员可访问）
     *
     * @param id 主键
     * @return 单条数据
     */
    @SaCheckRole("admin")
    @Operation(summary = "通过主键查询单条数据（管理员）")
    @GetMapping("list/{id}")
    public ResponseEntity<Result<User>> queryById(@PathVariable Long id) {
        User user = userService.getById(id);
        user.setPassword(null); // 脱敏处理
        return Result.<User>ok(user).toResponseEntity();
    }

    /**
     * 获取用户列表（仅管理员可访问）
     */
    @SaCheckRole("admin")
    @Operation(summary = "获取用户列表（管理员）")
    @GetMapping("list")
    public ResponseEntity<Result<Object>> getUserList() {

        return Result.<Object>ok(userService.list()).toResponseEntity();
    }

    @SaCheckRole("admin")
    @Operation(summary = "根据id新增role")
    @PostMapping("addRole")
    public ResponseEntity<Result<Object>> addRole(@RequestParam Long id,@RequestParam String Role) {
        userService.addRole(id,Role);
        return Result.ok().toResponseEntity();

    }
    @SaCheckRole("admin")
    @Operation(summary = "根据id删除role")
    @PostMapping("removeRole")
    public ResponseEntity<Result<Object>>  removeRole(@RequestParam Long id,@RequestParam String Role) {
        userService.removeRole(id,Role);
        return Result.ok().toResponseEntity();

    }
}
