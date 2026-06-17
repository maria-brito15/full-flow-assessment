package com.saude.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.saude.model.Atendimento;
import com.saude.model.CategoriaProfissional;
import com.saude.model.ProfissionalSaude;
import com.saude.repository.AtendimentoRepository;
import com.saude.repository.ProfissionalRepository;

@WebMvcTest(AtendimentoController.class)
class AtendimentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AtendimentoRepository repository;

    @MockBean
    private ProfissionalRepository profissionalRepository;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void deveCriarAtendimentoComSucesso() throws Exception {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(1L);
        profissional.setNome("Dr. João");
        profissional.setCategorias(List.of(CategoriaProfissional.MEDICO));

        Atendimento atendimento = new Atendimento();
        atendimento.setId(1L);
        atendimento.setTitulo("Consulta");
        atendimento.setData(LocalDate.of(2025, 6, 20));
        atendimento.setHorario(LocalTime.of(14, 0));
        atendimento.setProfissional(profissional);

        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(profissional));
        when(repository.save(any(Atendimento.class))).thenReturn(atendimento);

        mockMvc.perform(post("/api/atendimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atendimento)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Consulta"));
    }

    @Test
    void deveListarAtendimentos() throws Exception {
        Atendimento a1 = new Atendimento();
        a1.setId(1L);
        a1.setTitulo("Consulta 1");
        a1.setData(LocalDate.now());

        Atendimento a2 = new Atendimento();
        a2.setId(2L);
        a2.setTitulo("Retorno");
        a2.setData(LocalDate.now().plusDays(1));

        when(repository.findAllByOrderByDataAscHorarioAsc()).thenReturn(Arrays.asList(a1, a2));

        mockMvc.perform(get("/api/atendimentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Consulta 1"))
                .andExpect(jsonPath("$[1].titulo").value("Retorno"));
    }

    @Test
    void deveBuscarAtendimentoPorId() throws Exception {
        Atendimento atendimento = new Atendimento();
        atendimento.setId(1L);
        atendimento.setTitulo("Consulta");

        when(repository.findById(1L)).thenReturn(Optional.of(atendimento));

        mockMvc.perform(get("/api/atendimentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Consulta"));
    }

    @Test
    void deveRetornar404_QuandoAtendimentoNaoExistir() throws Exception {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/atendimentos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarAtendimento() throws Exception {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(1L);

        Atendimento existente = new Atendimento();
        existente.setId(1L);
        existente.setTitulo("Consulta");
        existente.setProfissional(profissional);

        Atendimento atualizado = new Atendimento();
        atualizado.setId(1L);
        atualizado.setTitulo("Consulta Atualizada");
        atualizado.setData(LocalDate.of(2025, 6, 21));
        atualizado.setHorario(LocalTime.of(15, 0));
        atualizado.setProfissional(profissional);

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(profissional));
        when(repository.save(any(Atendimento.class))).thenReturn(atualizado);

        mockMvc.perform(put("/api/atendimentos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Consulta Atualizada"));
    }

    @Test
    void deveDeletarAtendimento() throws Exception {
        Atendimento atendimento = new Atendimento();
        atendimento.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(atendimento));

        mockMvc.perform(delete("/api/atendimentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Atendimento removido com sucesso"));
    }

    @Test
    void deveBuscarPorData() throws Exception {
        LocalDate data = LocalDate.of(2025, 6, 20);
        Atendimento a = new Atendimento();
        a.setId(1L);
        a.setTitulo("Consulta");
        a.setData(data);

        when(repository.findByDataOrderByHorarioAsc(data)).thenReturn(Arrays.asList(a));

        mockMvc.perform(get("/api/atendimentos/data/2025-06-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Consulta"));
    }
}