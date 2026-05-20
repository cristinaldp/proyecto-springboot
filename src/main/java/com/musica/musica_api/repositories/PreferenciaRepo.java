package com.musica.musica_api.repositories;

import com.musica.musica_api.models.Preferencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreferenciaRepo extends JpaRepository<Preferencia, Integer> {

    Optional<Preferencia> findByIdUsuario(Integer idUsuario);
}
