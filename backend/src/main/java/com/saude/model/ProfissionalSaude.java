package com.saude.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profissionais")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfissionalSaude {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Column(length = 100, nullable = false)
    private String nome;

    @Column(length = 20)
    private String telefone;

    @Column(length = 200)
    private String endereco;

    @NotEmpty(message = "Ao menos uma categoria é obrigatória")
    @ElementCollection(targetClass = CategoriaProfissional.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "profissional_categorias", joinColumns = @JoinColumn(name = "profissional_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", length = 20, nullable = false)
    private List<CategoriaProfissional> categorias = new ArrayList<>();

    @Column(name = "criado_em")
    private LocalDateTime criadoEm = LocalDateTime.now();
}