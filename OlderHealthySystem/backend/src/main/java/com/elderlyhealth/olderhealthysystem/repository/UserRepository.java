package com.elderlyhealth.olderhealthysystem.repository;

import com.elderlyhealth.olderhealthysystem.entity.User;
import com.elderlyhealth.olderhealthysystem.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 1. 通过用户名查找用户
    Optional<User> findByUsername(String username);

    // 2. 通过邮箱查找用户
    Optional<User> findByEmail(String email);

    // 3. 通过角色查找用户
    List<User> findByRole(UserRole role);

    // 4. 通过手机号查找用户
    Optional<User> findByPhone(String phone);

    // 5. 查找特定角色的所有用户（分页/排序）
    List<User> findByRoleOrderByCreatedAtDesc(UserRole role);

    // 6. 查找某段时间内注册的用户
    List<User> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    // 7. 通过真实姓名模糊查询
    List<User> findByRealNameContaining(String realName);

    // 8. 查找医生的科室
    List<User> findByRoleAndDepartment(UserRole role, String department);

    // 9. 查找家属关联的老人
    @Query("SELECT u.relatedElderly FROM User u WHERE u.id = :familyId AND u.role = 'FAMILY'")
    List<User> findElderlyByFamilyId(@Param("familyId") Long familyId);

    // 10. 统计各角色人数
    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();

    // 11. 查找60岁以上的老人
    @Query("SELECT u FROM User u WHERE u.role = 'ELDERLY' AND u.dateOfBirth <= :sixtyYearsAgo")
    List<User> findElderlyOver60(@Param("sixtyYearsAgo") LocalDateTime sixtyYearsAgo);

    // 12. 通过用户名或真实姓名搜索
    List<User> findByUsernameContainingOrRealNameContaining(String username, String realName);
}