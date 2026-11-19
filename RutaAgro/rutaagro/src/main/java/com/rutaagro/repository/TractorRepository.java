package com.rutaagro.repository;

import com.rutaagro.model.Tractor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TractorRepository extends JpaRepository<Tractor, UUID> {

    List<Tractor> findAllByDeletedFalse();

    Optional<Tractor> findByIdAndDeletedFalse(UUID id);
}
