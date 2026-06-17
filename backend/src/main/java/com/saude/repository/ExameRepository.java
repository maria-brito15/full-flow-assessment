package com.saude.repository;

import com.saude.model.ExameLaboratorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExameRepository extends JpaRepository<ExameLaboratorio, Long> {

    List<ExameLaboratorio> findByAtendimentoId(Long atendimentoId);
}