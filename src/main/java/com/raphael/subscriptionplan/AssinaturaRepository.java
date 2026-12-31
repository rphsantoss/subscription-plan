package com.raphael.subscriptionplan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AssinaturaRepository extends JpaRepository<Assinatura, Long> {

    List<Assinatura> findByStatusAndCarenciaAteBetween(StatusAssinatura status, LocalDate inicio, LocalDate fim);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Assinatura a set a.status = SUSPENSA
            where a.status = EM_CARENCIA and a.carenciaAte < :hoje
            """)
    int suspenderVencidas(@Param("hoje") LocalDate hoje);
}
