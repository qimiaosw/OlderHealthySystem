package com.elderlyhealth.olderhealthysystem.controller;

import com.elderlyhealth.olderhealthysystem.entity.User;
import com.elderlyhealth.olderhealthysystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:8080") // 允许跨域，方便前端调用
public class UserController {

    @Autowired
    private UserService userService;

    // 1. 获取所有用户
    @GetMapping
    public Result getAllUsers() {
        List<User> users = userService.getAllUsers();
        return Result.success("获取成功", users);
    }

    // 2. 用户注册
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        try {
            User registeredUser = userService.registerUser(user);
            return Result.success("注册成功", registeredUser);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 3. 用户登录
    @PostMapping("/login")
    public Result login(@RequestParam String username,
                        @RequestParam String password) {
        try {
            User user = userService.login(username, password);
            return Result.success("登录成功", user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 4. 根据ID获取用户
    @GetMapping("/{id}")
    public Result getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            return Result.success("获取成功", user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 5. 更新用户信息
    @PutMapping("/{id}")
    public Result updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            User updatedUser = userService.updateUser(id, user);
            return Result.success("更新成功", updatedUser);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 6. 删除用户
    @DeleteMapping("/{id}")
    public Result deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return Result.success("删除成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 7. 根据角色查询
    @GetMapping("/role/{role}")
    public Result getUsersByRole(@PathVariable String role) {
        try {
            List<User> users = userService.getUsersByRole(role);
            return Result.success("获取成功", users);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 8. 搜索用户
    @GetMapping("/search")
    public Result searchUsers(@RequestParam(required = false) String keyword) {
        List<User> users = userService.searchUsers(keyword);
        return Result.success("搜索成功", users);
    }

    // 9. 获取医生列表
    @GetMapping("/doctors")
    public Result getAllDoctors() {
        List<User> doctors = userService.getAllDoctors();
        return Result.success("获取成功", doctors);
    }

    // 10. 获取老人列表
    @GetMapping("/elderly")
    public Result getAllElderly() {
        List<User> elderly = userService.getAllElderly();
        return Result.success("获取成功", elderly);
    }

    // 11. 系统统计
    @GetMapping("/statistics")
    public Result getStatistics() {
        Map<String, Object> stats = userService.getStatistics();
        return Result.success("获取成功", stats);
    }

    // 12. 关联家属和老人
    @PostMapping("/family/{familyId}/elderly/{elderlyId}")
    public Result addElderlyRelation(@PathVariable Long familyId,
                                     @PathVariable Long elderlyId) {
        try {
            userService.addFamilyElderlyRelation(familyId, elderlyId);
            return Result.success("关联成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 13. 获取家属关联的老人
    @GetMapping("/family/{familyId}/elderly")
    public Result getRelatedElderly(@PathVariable Long familyId) {
        try {
            List<User> elderly = userService.getRelatedElderly(familyId);
            return Result.success("获取成功", elderly);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 14. 计算老人年龄
    @GetMapping("/{id}/age")
    public Result getAge(@PathVariable Long id) {
        try {
            Integer age = userService.calculateAge(id);
            return Result.success("计算成功", age);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 统一返回结果类
    public static class Result {
        private int code;
        private String msg;
        private Object data;

        public static Result success(String msg, Object data) {
            Result result = new Result();
            result.code = 200;
            result.msg = msg;
            result.data = data;
            return result;
        }

        public static Result error(String msg) {
            Result result = new Result();
            result.code = 500;
            result.msg = msg;
            return result;
        }

        // getters
        public int getCode() { return code; }
        public String getMsg() { return msg; }
        public Object getData() { return data; }
    }
}