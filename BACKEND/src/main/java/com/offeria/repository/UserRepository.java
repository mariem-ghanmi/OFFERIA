package com.offeria.repository;

import com.offeria.entity.User;
import com.offeria.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByStatus(UserStatus status);
    List<User> findByIdIn(Collection<Long> ids);
    List<User> findByDeletionRequestedAtBeforeAndStatusNot(LocalDateTime before, UserStatus status);

    @Query("select u from User u join u.roles r where r.name = 'ADMIN' and u.status = com.offeria.enums.UserStatus.ACTIVE")
    List<User> findActiveAdmins();
}
