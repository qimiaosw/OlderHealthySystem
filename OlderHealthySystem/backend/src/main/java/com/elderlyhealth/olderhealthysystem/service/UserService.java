package com.elderlyhealth.olderhealthysystem.service;

import com.elderlyhealth.olderhealthysystem.entity.User;
import com.elderlyhealth.olderhealthysystem.entity.UserRole;
import com.elderlyhealth.olderhealthysystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // 1. 获取所有用户
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // 2. 根据ID获取用户
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID: " + id));
    }

    // 3. 用户注册
    public User registerUser(User user) {
        // 验证用户名是否已存在
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("用户名已存在: " + user.getUsername());
        }

        // 验证手机号是否已存在
        if (userRepository.findByPhone(user.getPhone()).isPresent()) {
            throw new RuntimeException("手机号已注册: " + user.getPhone());
        }

        // 验证邮箱是否已存在
        if (StringUtils.hasText(user.getEmail()) &&
                userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("邮箱已注册: " + user.getEmail());
        }

        return userRepository.save(user);
    }

    // 4. 用户登录
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户名不存在"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }

        return user;
    }

    // 5. 更新用户信息
    public User updateUser(Long id, User updatedUser) {
        User existingUser = getUserById(id);

        // 更新基本信息
        if (updatedUser.getRealName() != null) {
            existingUser.setRealName(updatedUser.getRealName());
        }
        if (updatedUser.getEmail() != null) {
            existingUser.setEmail(updatedUser.getEmail());
        }
        if (updatedUser.getPhone() != null) {
            existingUser.setPhone(updatedUser.getPhone());
        }
        if (updatedUser.getAvatar() != null) {
            existingUser.setAvatar(updatedUser.getAvatar());
        }

        // 根据角色更新特定信息
        if (UserRole.ELDERLY.equals(existingUser.getRole())) {
            if (updatedUser.getDateOfBirth() != null) {
                existingUser.setDateOfBirth(updatedUser.getDateOfBirth());
            }
            if (updatedUser.getGender() != null) {
                existingUser.setGender(updatedUser.getGender());
            }
            if (updatedUser.getMedicalHistory() != null) {
                existingUser.setMedicalHistory(updatedUser.getMedicalHistory());
            }
        } else if (UserRole.DOCTOR.equals(existingUser.getRole())) {
            if (updatedUser.getDoctorTitle() != null) {
                existingUser.setDoctorTitle(updatedUser.getDoctorTitle());
            }
            if (updatedUser.getDepartment() != null) {
                existingUser.setDepartment(updatedUser.getDepartment());
            }
        }

        return userRepository.save(existingUser);
    }

    // 6. 删除用户
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("用户不存在，ID: " + id);
        }
        userRepository.deleteById(id);
    }

    // 7. 根据角色查询用户
    public List<User> getUsersByRole(String roleStr) {
        try {
            UserRole role = UserRole.valueOf(roleStr.toUpperCase());
            return userRepository.findByRole(role);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("无效的角色类型: " + roleStr);
        }
    }

    // 8. 搜索用户
    public List<User> searchUsers(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return getAllUsers();
        }
        return userRepository.findByUsernameContainingOrRealNameContaining(keyword, keyword);
    }

    // 9. 获取医生列表
    public List<User> getAllDoctors() {
        return userRepository.findByRole(UserRole.DOCTOR);
    }

    // 10. 获取老人列表
    public List<User> getAllElderly() {
        return userRepository.findByRole(UserRole.ELDERLY);
    }

    // 11. 统计信息
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 统计各角色人数
        List<Object[]> roleCounts = userRepository.countUsersByRole();
        Map<String, Long> roleStats = new HashMap<>();
        for (Object[] row : roleCounts) {
            roleStats.put(row[0].toString(), (Long) row[1]);
        }
        stats.put("roleStatistics", roleStats);

        // 总人数
        stats.put("totalUsers", userRepository.count());

        // 今日新增
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime yesterday = today.minusDays(1);
        stats.put("todayNewUsers", userRepository.findByCreatedAtBetween(yesterday, today).size());

        return stats;
    }

    // 12. 关联家属和老人
    public void addFamilyElderlyRelation(Long familyId, Long elderlyId) {
        User family = getUserById(familyId);
        User elderly = getUserById(elderlyId);

        if (!UserRole.FAMILY.equals(family.getRole())) {
            throw new RuntimeException("用户不是家属，无法关联老人");
        }
        if (!UserRole.ELDERLY.equals(elderly.getRole())) {
            throw new RuntimeException("目标用户不是老人，无法被关联");
        }

        if (!family.getRelatedElderly().contains(elderly)) {
            family.getRelatedElderly().add(elderly);
            userRepository.save(family);
        }
    }

    // 13. 获取关联的老人
    public List<User> getRelatedElderly(Long familyId) {
        return userRepository.findElderlyByFamilyId(familyId);
    }

    // 14. 计算老人年龄
    public Integer calculateAge(Long elderlyId) {
        User elderly = getUserById(elderlyId);
        if (!UserRole.ELDERLY.equals(elderly.getRole())) {
            throw new RuntimeException("用户不是老人");
        }
        if (elderly.getDateOfBirth() == null) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        return Period.between(
                elderly.getDateOfBirth().toLocalDate(),
                now.toLocalDate()
        ).getYears();
    }
}