package com.saude.controller;

import com.saude.model.ExameLaboratorio;
import com.saude.model.Atendimento;
import com.saude.repository.ExameRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExameController.class)
class ExameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExameRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveListarExames() throws Exception {
        ExameLaboratorio e1 = new ExameLaboratorio();
        e1.setId(1L);
        e1.setDescricao("Hemograma");

        ExameLaboratorio e2 = new ExameLaboratorio();
        e2.setId(2L);
        e2.setDescricao("Glicemia");

        when(repository.findAll()).thenReturn(Arrays.asList(e1, e2));

        mockMvc.perform(get("/api/exames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descricao").value("Hemograma"))
                .andExpect(jsonPath("$[1].descricao").value("Glicemia"));
    }

    @Test
    void deveBuscarExamePorId() throws Exception {
        ExameLaboratorio exame = new ExameLaboratorio();
        exame.setId(1L);
        exame.setDescricao("Hemograma");
        exame.setPosologia("Coletar em jejum");

        when(repository.findById(1L)).thenReturn(Optional.of(exame));

        mockMvc.perform(get("/api/exames/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Hemograma"))
                .andExpect(jsonPath("$.posologia").value("Coletar em jejum"));
    }

    @Test
    void deveRetornar404_QuandoExameNaoExistir() throws Exception {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/exames/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarExame() throws Exception {
        ExameLaboratorio existente = new ExameLaboratorio();
        existente.setId(1L);
        existente.setDescricao("Hemograma");

        ExameLaboratorio atualizado = new ExameLaboratorio();
        atualizado.setId(1L);
        atualizado.setDescricao("Hemograma Completo");
        atualizado.setPosologia("Jejum de 8h");

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(ExameLaboratorio.class))).thenReturn(atualizado);

        mockMvc.perform(put("/api/exames/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Hemograma Completo"));
    }

    @Test
    void deveDeletarExame() throws Exception {
        ExameLaboratorio exame = new ExameLaboratorio();
        exame.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(exame));

        mockMvc.perform(delete("/api/exames/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Exame removido com sucesso"));
    }

    @Test
    void deveBuscarExamesPorAtendimento() throws Exception {
        Atendimento atendimento = new Atendimento();
        atendimento.setId(1L);

        ExameLaboratorio e1 = new ExameLaboratorio();
        e1.setId(1L);
        e1.setDescricao("Hemograma");
        e1.setAtendimento(atendimento);

        ExameLaboratorio e2 = new ExameLaboratorio();
        e2.setId(2L);
        e2.setDescricao("Glicemia");
        e2.setAtendimento(atendimento);

        when(repository.findByAtendimentoId(1L)).thenReturn(Arrays.asList(e1, e2));

        mockMvc.perform(get("/api/exames/atendimento/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descricao").value("Hemograma"))
                .andExpect(jsonPath("$[1].descricao").value("Glicemia"));
    }
}