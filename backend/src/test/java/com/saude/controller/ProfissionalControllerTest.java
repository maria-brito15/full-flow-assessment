package com.saude.controller;

import com.saude.model.ProfissionalSaude;
import com.saude.model.CategoriaProfissional;
import com.saude.repository.ProfissionalRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfissionalController.class)
class ProfissionalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfissionalRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCriarProfissionalComSucesso() throws Exception {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(1L);
        profissional.setNome("Dr. João");
        profissional.setTelefone("11999999999");
        profissional.setEndereco("Rua A, 123");
        profissional.setCategorias(List.of(CategoriaProfissional.MEDICO));

        when(repository.save(any(ProfissionalSaude.class))).thenReturn(profissional);

        mockMvc.perform(post("/api/profissionais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(profissional)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Dr. João"))
                .andExpect(jsonPath("$.categorias[0]").value("MEDICO"));
    }

    @Test
    void deveListarProfissionais() throws Exception {
        ProfissionalSaude p1 = new ProfissionalSaude();
        p1.setId(1L);
        p1.setNome("Ana");
        p1.setCategorias(List.of(CategoriaProfissional.PSICOLOGO));

        ProfissionalSaude p2 = new ProfissionalSaude();
        p2.setId(2L);
        p2.setNome("Carlos");
        p2.setCategorias(List.of(CategoriaProfissional.FISIOTERAPEUTA));

        when(repository.findAllByOrderByNomeAsc()).thenReturn(Arrays.asList(p1, p2));

        mockMvc.perform(get("/api/profissionais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Ana"))
                .andExpect(jsonPath("$[1].nome").value("Carlos"));
    }

    @Test
    void deveBuscarPorId_QuandoExistir() throws Exception {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(1L);
        profissional.setNome("Dra. Maria");
        profissional.setCategorias(List.of(CategoriaProfissional.MEDICO));

        when(repository.findById(1L)).thenReturn(Optional.of(profissional));

        mockMvc.perform(get("/api/profissionais/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Dra. Maria"));
    }

    @Test
    void deveRetornar404_QuandoProfissionalNaoExistir() throws Exception {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/profissionais/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarProfissional() throws Exception {
        ProfissionalSaude existente = new ProfissionalSaude();
        existente.setId(1L);
        existente.setNome("Dr. João");
        existente.setCategorias(List.of(CategoriaProfissional.MEDICO));

        ProfissionalSaude atualizado = new ProfissionalSaude();
        atualizado.setId(1L);
        atualizado.setNome("Dr. João Silva");
        atualizado.setTelefone("11988888888");
        atualizado.setEndereco("Rua B, 456");
        atualizado.setCategorias(List.of(CategoriaProfissional.MEDICO));

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(ProfissionalSaude.class))).thenReturn(atualizado);

        mockMvc.perform(put("/api/profissionais/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Dr. João Silva"));
    }

    @Test
    void deveDeletarProfissional() throws Exception {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(profissional));

        mockMvc.perform(delete("/api/profissionais/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Profissional removido com sucesso"));
    }

    @Test
    void deveBuscarPorCategoria() throws Exception {
        ProfissionalSaude p = new ProfissionalSaude();
        p.setId(1L);
        p.setNome("Fisio Ana");
        p.setCategorias(List.of(CategoriaProfissional.FISIOTERAPEUTA));

        when(repository.findByCategoriasContaining(CategoriaProfissional.FISIOTERAPEUTA))
                .thenReturn(Arrays.asList(p));

        mockMvc.perform(get("/api/profissionais/categoria/FISIOTERAPEUTA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Fisio Ana"));
    }

    @Test
    void deveBuscarProfissionalComMultiplasCategorias() throws Exception {
        ProfissionalSaude p = new ProfissionalSaude();
        p.setId(2L);
        p.setNome("Ana Fisio-Psico");
        p.setCategorias(List.of(CategoriaProfissional.FISIOTERAPEUTA, CategoriaProfissional.PSICOLOGO));

        when(repository.findByCategoriasContaining(CategoriaProfissional.PSICOLOGO))
                .thenReturn(Arrays.asList(p));

        mockMvc.perform(get("/api/profissionais/categoria/PSICOLOGO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Ana Fisio-Psico"))
                .andExpect(jsonPath("$[0].categorias.length()").value(2));
    }
}