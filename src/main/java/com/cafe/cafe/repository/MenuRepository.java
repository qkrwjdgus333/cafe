package com.cafe.cafe.repository;

import com.cafe.cafe.domain.Menu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MenuRepository extends JpaRepository<Menu, UUID> {

    List<Menu> findAllByOrderByIdAsc();
    
}
