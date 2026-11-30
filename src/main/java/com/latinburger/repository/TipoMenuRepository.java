package com.latinburger.repository;

import com.latinburger.entity.TipoMenu;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoMenuRepository extends JpaRepository<TipoMenu, Integer> {

    Optional<TipoMenu> findFirstByNombreMenu(String nombreMenu);
}
