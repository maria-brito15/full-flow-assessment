package com.saude.controller;

import com.saude.model.Atendimento;
import com.saude.model.Receita;
import com.saude.model.ExameLaboratorio;
import com.saude.model.TipoReceita;
import com.saude.repository.AtendimentoRepository;
import com.saude.repository.ProfissionalRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/atendimentos")
@CrossOrigin(origins = "*")
public class AtendimentoController {

    private final AtendimentoRepository repository;
    private final ProfissionalRepository profissionalRepository;

    public AtendimentoController(AtendimentoRepository repository, ProfissionalRepository profissionalRepository) {
        this.repository = repository;
        this.profissionalRepository = profissionalRepository;
    }

    @PostMapping
    public ResponseEntity<?> criar(@Valid @RequestBody Atendimento atendimento) {
        if (atendimento.getProfissional() == null || atendimento.getProfissional().getId() == null) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Profissional é obrigatório"));
        }
        var profissional = profissionalRepository.findById(atendimento.getProfissional().getId());
        if (profissional.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Profissional não encontrado"));
        }
        atendimento.setProfissional(profissional.get());
        Atendimento salvo = repository.save(atendimento);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @GetMapping
    public ResponseEntity<List<Atendimento>> listar() {
        return ResponseEntity.ok(repository.findAllByOrderByDataAscHorarioAsc());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/data/{data}")
    public ResponseEntity<List<Atendimento>> buscarPorData(@PathVariable String data) {
        var dataParsed = java.time.LocalDate.parse(data);
        return ResponseEntity.ok(repository.findByDataOrderByHorarioAsc(dataParsed));
    }

    @GetMapping("/profissional/{profissionalId}")
    public ResponseEntity<List<Atendimento>> buscarPorProfissional(@PathVariable Long profissionalId) {
        return ResponseEntity.ok(repository.findByProfissionalId(profissionalId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody Atendimento dados) {
        return repository.findById(id)
                .map(atendimento -> {
                    atendimento.setData(dados.getData());
                    atendimento.setHorario(dados.getHorario());
                    atendimento.setTitulo(dados.getTitulo());
                    atendimento.setLinkVideoConferencia(dados.getLinkVideoConferencia());
                    if (dados.getProfissional() != null && dados.getProfissional().getId() != null) {
                        profissionalRepository.findById(dados.getProfissional().getId())
                                .ifPresent(atendimento::setProfissional);
                    }
                    return ResponseEntity.ok(repository.save(atendimento));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletar(@PathVariable Long id) {
        return repository.findById(id)
                .map(atendimento -> {
                    repository.delete(atendimento);
                    return ResponseEntity.ok(Map.of("mensagem", "Atendimento removido com sucesso"));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/receitas")
    public ResponseEntity<?> adicionarReceita(@PathVariable Long id, @Valid @RequestBody Receita receita) {
        return repository.findById(id)
                .map(atendimento -> {
                    boolean tipoValido = atendimento.getProfissional().getCategorias().stream()
                            .anyMatch(categoria -> tipoPermitido(categoria) == receita.getTipo());
                    if (!tipoValido) {
                        return ResponseEntity.badRequest()
                                .body(Map.of("erro", "Tipo de receita não permitido para esta categoria profissional"));
                    }
                    receita.setAtendimento(atendimento);
                    atendimento.getReceitas().add(receita);
                    return ResponseEntity.ok(repository.save(atendimento));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private TipoReceita tipoPermitido(com.saude.model.CategoriaProfissional categoria) {
        return switch (categoria) {
            case MEDICO -> TipoReceita.REMEDIO;
            case FISIOTERAPEUTA -> TipoReceita.ATIVIDADE_FISICA;
            case PSICOLOGO -> TipoReceita.ATIVIDADE_MENTAL;
        };
    }

    @PostMapping("/{id}/exames")
    public ResponseEntity<?> adicionarExame(@PathVariable Long id, @Valid @RequestBody ExameLaboratorio exame) {
        return repository.findById(id)
                .map(atendimento -> {
                    exame.setAtendimento(atendimento);
                    atendimento.getExames().add(exame);
                    return ResponseEntity.ok(repository.save(atendimento));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}