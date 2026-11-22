
package com.fixmyneed.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fixmyneed.entity.User;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleAndServiceCategoryIgnoreCaseAndLocationContainingIgnoreCaseAndAvailableTrue(
            String role,
            String serviceCategory,
            String location
    );
}
