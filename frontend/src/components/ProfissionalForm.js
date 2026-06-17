import React, { useState, useEffect } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { profissionalService } from "../services/api";

function ProfissionalForm() {
  const navigate = useNavigate();
  const { id } = useParams();
  const [profissional, setProfissional] = useState({
    nome: "",
    telefone: "",
    endereco: "",
    categorias: [],
  });

  useEffect(() => {
    if (id) {
      profissionalService.buscar(id).then((res) => setProfissional(res.data));
    }
  }, [id]);

  const CATEGORIAS_DISPONIVEIS = [
    { value: "MEDICO", label: "Médico" },
    { value: "FISIOTERAPEUTA", label: "Fisioterapeuta" },
    { value: "PSICOLOGO", label: "Psicólogo" },
  ];

  const toggleCategoria = (valor) => {
    setProfissional((prev) => {
      const jaSelecionada = prev.categorias.includes(valor);
      const categorias = jaSelecionada
        ? prev.categorias.filter((c) => c !== valor)
        : [...prev.categorias, valor];
      return { ...prev, categorias };
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (profissional.categorias.length === 0) return;
    try {
      if (id) {
        await profissionalService.atualizar(id, profissional);
      } else {
        await profissionalService.criar(profissional);
      }
      navigate("/profissionais");
    } catch (error) {
      console.error("Erro ao salvar profissional:", error);
    }
  };

  return (
    <div>
      <h2>{id ? "Editar Profissional" : "Novo Profissional"}</h2>
      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Nome *</label>
          <input
            type="text"
            value={profissional.nome}
            required
            onChange={(e) =>
              setProfissional({ ...profissional, nome: e.target.value })
            }
          />
        </div>
        <div className="form-group">
          <label>Telefone</label>
          <input
            type="text"
            value={profissional.telefone}
            onChange={(e) =>
              setProfissional({ ...profissional, telefone: e.target.value })
            }
          />
        </div>
        <div className="form-group">
          <label>Endereço</label>
          <input
            type="text"
            value={profissional.endereco}
            onChange={(e) =>
              setProfissional({ ...profissional, endereco: e.target.value })
            }
          />
        </div>
        <div className="form-group">
          <label>
            Categoria{CATEGORIAS_DISPONIVEIS.length > 1 ? "s" : ""} *
          </label>
          <div style={{ display: "flex", gap: "16px", flexWrap: "wrap" }}>
            {CATEGORIAS_DISPONIVEIS.map((cat) => (
              <label
                key={cat.value}
                style={{ display: "flex", alignItems: "center", gap: "6px" }}
              >
                <input
                  type="checkbox"
                  checked={profissional.categorias.includes(cat.value)}
                  onChange={() => toggleCategoria(cat.value)}
                />
                {cat.label}
              </label>
            ))}
          </div>
          {profissional.categorias.length === 0 && (
            <small style={{ color: "#c0392b" }}>
              Selecione ao menos uma categoria
            </small>
          )}
        </div>
        <button type="submit" className="btn btn-primary">
          Salvar
        </button>
        <button
          type="button"
          className="btn"
          onClick={() => navigate("/profissionais")}
        >
          Cancelar
        </button>
      </form>
    </div>
  );
}

export default ProfissionalForm;
