package com.saku.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.saku.backend.entity.Icon;
import com.saku.backend.entity.enums.IconCategory;

@Repository
public interface IconRepository extends JpaRepository<Icon, Integer> {
    List<Icon> findAllByOrderByIdAsc();
    List<Icon> findAllByCategoryOrderByIdAsc(IconCategory category);
}
