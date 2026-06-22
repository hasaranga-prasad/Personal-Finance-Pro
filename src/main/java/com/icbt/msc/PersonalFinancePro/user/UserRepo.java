package com.icbt.msc.PersonalFinancePro.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    @Query("SELECT r.name FROM User u JOIN u.roles r WHERE u.email = :email")
    String findRoleNameByEmail(@Param("email") String email);
    boolean existsByEmail(String email);
    @Query("SELECT u FROM User u ORDER BY u.createdDate DESC")
    List<User> findAllUsersOrderedByCreationDate();
}
