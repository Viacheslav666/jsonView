package org.example.jsonview.repository;

import org.example.jsonview.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("select distinct u from User u left join fetch u.orders where u.id = :id")
    Optional<User> findDetailById(@Param("id") Long id);
}
