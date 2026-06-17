import React, { useState, useEffect } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { exameService, atendimentoService } from "../services/api";

function ExameForm() {
  const navigate = useNavigate();
  const { id } = useParams();
  const [exame, setExame] = useState({
    descricao: "",
    posologia: "",
    atendimento: null,
  });
  const [atendimentos, setAtendimentos] = useState([]);

  useEffect(() => {
    atendimentoService.listar().then((res) => setAtendimentos(res.data));
    if (id) {
      exameService.buscar(id).then((res) => setExame(res.data));
    }
  }, [id]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (id) {
        await exameService.atualizar(id, exame);
      } else {
        const payload = { ...exame, atendimento: exame.atendimento };
        await atendimentoService.adicionarExame(exame.atendimento.id, payload);
      }
      navigate("/exames");
    } catch (error) {
      console.error("Erro ao salvar exame:", error);
    }
  };

  return (
    <div>
      <h2>{id ? "Editar Exame" : "Novo Exame"}</h2>
      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Descrição *</label>
          <textarea
            value={exame.descricao}
            required
            onChange={(e) => setExame({ ...exame, descricao: e.target.value })}
          />
        </div>
        <div className="form-group">
          <label>Posologia</label>
          <input
            type="text"
            value={exame.posologia}
            onChange={(e) => setExame({ ...exame, posologia: e.target.value })}
          />
        </div>
        {!id && (
          <div className="form-group">
            <label>Atendimento *</label>
            <select
              value={exame.atendimento?.id || ""}
              required
              onChange={(e) =>
                setExame({
                  ...exame,
                  atendimento: e.target.value
                    ? { id: parseInt(e.target.value) }
                    : null,
                })
              }
            >
              <option value="">Selecione um atendimento</option>
              {atendimentos.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.titulo} - {a.data}
                </option>
              ))}
            </select>
          </div>
        )}
        <button type="submit" className="btn btn-primary">
          Salvar
        </button>
        <button
          type="button"
          className="btn"
          onClick={() => navigate("/exames")}
        >
          Cancelar
        </button>
      </form>
    </div>
  );
}

export default ExameForm;
