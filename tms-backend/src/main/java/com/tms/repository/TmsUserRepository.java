package com.tms.repository;

import com.tms.entity.TmsUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TmsUserRepository extends JpaRepository<TmsUser, Long> {
    Optional<TmsUser> findByUsername(String username);
    boolean existsByUsername(String username);
}
