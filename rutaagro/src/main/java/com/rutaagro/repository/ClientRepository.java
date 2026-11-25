package com.rutaagro.repository;

import com.rutaagro.model.Client;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    List<Client> findAllByDeletedFalse();

    Optional<Client> findByIdAndDeletedFalse(UUID id);

    // inclui excluídos: a constraint UNIQUE do banco também os inclui
    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, UUID id);
}
