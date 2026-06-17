package com.saude;

import com.saude.model.ProfissionalSaude;
import com.saude.model.CategoriaProfissional;
import com.saude.model.Atendimento;
import com.saude.model.Receita;
import com.saude.model.TipoReceita;
import com.saude.model.ExameLaboratorio;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void deveExecutarFluxoCompletoProfissionalEAtendimento() throws Exception {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setNome("Dr. Carlos");
        profissional.setTelefone("11988887777");
        profissional.setEndereco("Av. Principal, 100");
        profissional.setCategorias(List.of(CategoriaProfissional.MEDICO));

        MvcResult resultProf = mockMvc.perform(post("/api/profissionais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(profissional)))
                .andExpect(status().isCreated())
                .andReturn();

        Long profId = objectMapper.readTree(resultProf.getResponse().getContentAsString())
                .get("id").asLong();

        Atendimento atendimento = new Atendimento();
        atendimento.setTitulo("Consulta de Rotina");
        atendimento.setData(LocalDate.now().plusDays(1));
        atendimento.setHorario(LocalTime.of(9, 0));
        atendimento.setLinkVideoConferencia("https://meet.google.com/abc-defg-hij");
        ProfissionalSaude profRef = new ProfissionalSaude();
        profRef.setId(profId);
        atendimento.setProfissional(profRef);

        MvcResult resultAtend = mockMvc.perform(post("/api/atendimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atendimento)))
                .andExpect(status().isCreated())
                .andReturn();

        Long atendId = objectMapper.readTree(resultAtend.getResponse().getContentAsString())
                .get("id").asLong();

        Receita receita = new Receita();
        receita.setTipo(TipoReceita.REMEDIO);
        receita.setDescricao("Paracetamol 500mg, 1 comprimido a cada 6h");

        mockMvc.perform(post("/api/atendimentos/" + atendId + "/receitas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(receita)))
                .andExpect(status().isOk());

        ExameLaboratorio exame = new ExameLaboratorio();
        exame.setDescricao("Hemograma completo");
        exame.setPosologia("Coletar em jejum de 12h");

        mockMvc.perform(post("/api/atendimentos/" + atendId + "/exames")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(exame)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/atendimentos/" + atendId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.receitas.length()").value(1))
                .andExpect(jsonPath("$.exames.length()").value(1))
                .andExpect(jsonPath("$.receitas[0].descricao").value("Paracetamol 500mg, 1 comprimido a cada 6h"))
                .andExpect(jsonPath("$.exames[0].descricao").value("Hemograma completo"));

        mockMvc.perform(delete("/api/atendimentos/" + atendId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/atendimentos/" + atendId))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveValidarTipoReceitaPorCategoria() throws Exception {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setNome("Fisio Ana");
        profissional.setCategorias(List.of(CategoriaProfissional.FISIOTERAPEUTA));
        profissional.setTelefone("11977776666");

        MvcResult resultProf = mockMvc.perform(post("/api/profissionais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(profissional)))
                .andExpect(status().isCreated())
                .andReturn();

        Long profId = objectMapper.readTree(resultProf.getResponse().getContentAsString())
                .get("id").asLong();

        Atendimento atendimento = new Atendimento();
        atendimento.setTitulo("Sessão de Fisioterapia");
        atendimento.setData(LocalDate.now().plusDays(2));
        atendimento.setHorario(LocalTime.of(10, 0));
        ProfissionalSaude profRef = new ProfissionalSaude();
        profRef.setId(profId);
        atendimento.setProfissional(profRef);

        MvcResult resultAtend = mockMvc.perform(post("/api/atendimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atendimento)))
                .andExpect(status().isCreated())
                .andReturn();

        Long atendId = objectMapper.readTree(resultAtend.getResponse().getContentAsString())
                .get("id").asLong();

        Receita receitaInvalida = new Receita();
        receitaInvalida.setTipo(TipoReceita.REMEDIO);
        receitaInvalida.setDescricao("Dipirona");

        mockMvc.perform(post("/api/atendimentos/" + atendId + "/receitas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(receitaInvalida)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Tipo de receita não permitido para esta categoria profissional"));

        Receita receitaValida = new Receita();
        receitaValida.setTipo(TipoReceita.ATIVIDADE_FISICA);
        receitaValida.setDescricao("Caminhada 30 min diários");

        mockMvc.perform(post("/api/atendimentos/" + atendId + "/receitas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(receitaValida)))
                .andExpect(status().isOk());
    }

    @Test
    void deveAceitarReceitaDeQualquerCategoriaQuandoProfissionalTemMultiplas() throws Exception {
        ProfissionalSaude profissional = new ProfissionalSaude();
        profissional.setNome("Ana Fisio-Psico");
        profissional.setCategorias(List.of(CategoriaProfissional.FISIOTERAPEUTA, CategoriaProfissional.PSICOLOGO));
        profissional.setTelefone("11966665555");

        MvcResult resultProf = mockMvc.perform(post("/api/profissionais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(profissional)))
                .andExpect(status().isCreated())
                .andReturn();

        Long profId = objectMapper.readTree(resultProf.getResponse().getContentAsString())
                .get("id").asLong();

        Atendimento atendimento = new Atendimento();
        atendimento.setTitulo("Sessão Multidisciplinar");
        atendimento.setData(LocalDate.now().plusDays(3));
        atendimento.setHorario(LocalTime.of(11, 0));
        ProfissionalSaude profRef = new ProfissionalSaude();
        profRef.setId(profId);
        atendimento.setProfissional(profRef);

        MvcResult resultAtend = mockMvc.perform(post("/api/atendimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atendimento)))
                .andExpect(status().isCreated())
                .andReturn();

        Long atendId = objectMapper.readTree(resultAtend.getResponse().getContentAsString())
                .get("id").asLong();

        Receita receitaFisica = new Receita();
        receitaFisica.setTipo(TipoReceita.ATIVIDADE_FISICA);
        receitaFisica.setDescricao("Alongamento diário");

        mockMvc.perform(post("/api/atendimentos/" + atendId + "/receitas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(receitaFisica)))
                .andExpect(status().isOk());

        Receita receitaMental = new Receita();
        receitaMental.setTipo(TipoReceita.ATIVIDADE_MENTAL);
        receitaMental.setDescricao("Meditação guiada");

        mockMvc.perform(post("/api/atendimentos/" + atendId + "/receitas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(receitaMental)))
                .andExpect(status().isOk());

        Receita receitaInvalida = new Receita();
        receitaInvalida.setTipo(TipoReceita.REMEDIO);
        receitaInvalida.setDescricao("Ibuprofeno");

        mockMvc.perform(post("/api/atendimentos/" + atendId + "/receitas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(receitaInvalida)))
                .andExpect(status().isBadRequest());
    }
}