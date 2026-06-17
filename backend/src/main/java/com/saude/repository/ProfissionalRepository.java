package com.saude.repository;

import com.saude.model.ProfissionalSaude;
import com.saude.model.CategoriaProfissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProfissionalRepository extends JpaRepository<ProfissionalSaude, Long> {

    List<ProfissionalSaude> findAllByOrderByNomeAsc();

    List<ProfissionalSaude> findByNomeContainingIgnoreCase(String nome);

    List<ProfissionalSaude> findByCategoriasContaining(CategoriaProfissional categoria);
}