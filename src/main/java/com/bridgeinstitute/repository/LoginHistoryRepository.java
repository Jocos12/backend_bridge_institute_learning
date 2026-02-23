package com.bridgeinstitute.repository;

import com.bridgeinstitute.entity.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {

    @Query("SELECT lh FROM LoginHistory lh JOIN FETCH lh.user ORDER BY lh.loginAt DESC")
    List<LoginHistory> findLastLogins(org.springframework.data.domain.Pageable pageable);

    @Query("SELECT lh FROM LoginHistory lh JOIN FETCH lh.user WHERE lh.loginAt >= :since ORDER BY lh.loginAt DESC")
    List<LoginHistory> findLoginsSince(@Param("since") java.time.LocalDateTime since);
}
