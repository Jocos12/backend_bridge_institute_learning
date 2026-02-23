package com.bridgeinstitute.repository;

import com.bridgeinstitute.entity.ContentResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentResourceRepository extends JpaRepository<ContentResource, Long> {

    List<ContentResource> findByUnitIdOrderByOrderIndexAsc(Long unitId);
}
