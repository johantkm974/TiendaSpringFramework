package com.example.demo.repository;

import com.example.demo.model.Banner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BannerRepository extends JpaRepository<Banner, Integer> {
    List<Banner> findByOrderByOrdenAsc();
    List<Banner> findByPaginaOrderByOrdenAsc(String pagina);
    List<Banner> findByPaginaAndActivo(String pagina, String activo);
}
