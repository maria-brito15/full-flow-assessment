import React, { useState, useEffect } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { atendimentoService, profissionalService } from "../services/api";

function AtendimentoForm() {
  const navigate = useNavigate();
  const { id } = useParams();
  const [atendimento, setAtendimento] = useState({
    data: "",
    horario: "",
    titulo: "",
    linkVideoConferencia: "",
    profissional: null,
  });
  const [profissionais, setProfissionais] = useState([]);
  const [receitas, setReceitas] = useState([]);
  const [exames, setExames] = useState([]);
  const [novaReceita, setNovaReceita] = useState({ tipo: "", descricao: "" });
  const [novoExame, setNovoExame] = useState({ descricao: "", posologia: "" });

  useEffect(() => {
    profissionalService.listar().then((res) => setProfissionais(res.data));
    if (id) {
      atendimentoService.buscar(id).then((res) => {
        setAtendimento(res.data);
        setReceitas(res.data.receitas || []);
        setExames(res.data.exames || []);
      });
    }
  }, [id]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const payload = { ...atendimento, receitas, exames };
      if (id) {
        await atendimentoService.atualizar(id, payload);
      } else {
        await atendimentoService.criar(payload);
      }
      navigate("/atendimentos");
    } catch (error) {
      console.error("Erro ao salvar atendimento:", error);
    }
  };

  const adicionarReceita = async () => {
    if (!novaReceita.tipo || !novaReceita.descricao) return;
    if (id) {
      try {
        await atendimentoService.adicionarReceita(id, novaReceita);
        const response = await atendimentoService.buscar(id);
        setReceitas(response.data.receitas || []);
        setNovaReceita({ tipo: "", descricao: "" });
      } catch (error) {
        console.error("Erro ao adicionar receita:", error);
      }
    } else {
      setReceitas([...receitas, { ...novaReceita }]);
      setNovaReceita({ tipo: "", descricao: "" });
    }
  };

  const adicionarExame = async () => {
    if (!novoExame.descricao) return;
    if (id) {
      try {
        await atendimentoService.adicionarExame(id, novoExame);
        const response = await atendimentoService.buscar(id);
        setExames(response.data.exames || []);
        setNovoExame({ descricao: "", posologia: "" });
      } catch (error) {
        console.error("Erro ao adicionar exame:", error);
      }
    } else {
      setExames([...exames, { ...novoExame }]);
      setNovoExame({ descricao: "", posologia: "" });
    }
  };

  return (
    <div>
      <h2>{id ? "Editar Atendimento" : "Novo Atendimento"}</h2>
      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Título *</label>
          <input
            type="text"
            value={atendimento.titulo}
            required
            onChange={(e) =>
              setAtendimento({ ...atendimento, titulo: e.target.value })
            }
          />
        </div>
        <div className="form-group">
          <label>Data *</label>
          <input
            type="date"
            value={atendimento.data}
            required
            onChange={(e) =>
              setAtendimento({ ...atendimento, data: e.target.value })
            }
          />
        </div>
        <div className="form-group">
          <label>Horário *</label>
          <input
            type="time"
            value={atendimento.horario}
            required
            onChange={(e) =>
              setAtendimento({ ...atendimento, horario: e.target.value })
            }
          />
        </div>
        <div className="form-group">
          <label>Link Video-Conferência</label>
          <input
            type="url"
            value={atendimento.linkVideoConferencia}
            onChange={(e) =>
              setAtendimento({
                ...atendimento,
                linkVideoConferencia: e.target.value,
              })
            }
          />
        </div>
        <div className="form-group">
          <label>Profissional *</label>
          <select
            value={atendimento.profissional?.id || ""}
            required
            onChange={(e) =>
              setAtendimento({
                ...atendimento,
                profissional: e.target.value
                  ? { id: parseInt(e.target.value) }
                  : null,
              })
            }
          >
            <option value="">Selecione um profissional</option>
            {profissionais.map((p) => (
              <option key={p.id} value={p.id}>
                {p.nome} - {(p.categorias || []).join(", ")}
              </option>
            ))}
          </select>
        </div>

        <h4>Receitas</h4>
        <div
          style={{
            display: "flex",
            gap: "10px",
            flexWrap: "wrap",
            marginBottom: "12px",
          }}
        >
          <select
            value={novaReceita.tipo}
            onChange={(e) =>
              setNovaReceita({ ...novaReceita, tipo: e.target.value })
            }
          >
            <option value="">Tipo</option>
            <option value="REMEDIO">Remédio</option>
            <option value="ATIVIDADE_FISICA">Atividade Física</option>
            <option value="ATIVIDADE_MENTAL">Atividade Mental</option>
          </select>
          <input
            type="text"
            placeholder="Descrição"
            value={novaReceita.descricao}
            onChange={(e) =>
              setNovaReceita({ ...novaReceita, descricao: e.target.value })
            }
          />
          <button
            type="button"
            className="btn btn-success"
            onClick={adicionarReceita}
          >
            +
          </button>
        </div>
        <ul>
          {receitas.map((r, i) => (
            <li key={i}>
              {r.tipo}: {r.descricao}
            </li>
          ))}
        </ul>

        <h4>Exames Laboratoriais</h4>
        <div
          style={{
            display: "flex",
            gap: "10px",
            flexWrap: "wrap",
            marginBottom: "12px",
          }}
        >
          <input
            type="text"
            placeholder="Descrição"
            value={novoExame.descricao}
            onChange={(e) =>
              setNovoExame({ ...novoExame, descricao: e.target.value })
            }
          />
          <input
            type="text"
            placeholder="Posologia"
            value={novoExame.posologia}
            onChange={(e) =>
              setNovoExame({ ...novoExame, posologia: e.target.value })
            }
          />
          <button
            type="button"
            className="btn btn-success"
            onClick={adicionarExame}
          >
            +
          </button>
        </div>
        <ul>
          {exames.map((e, i) => (
            <li key={i}>
              {e.descricao} {e.posologia ? `- ${e.posologia}` : ""}
            </li>
          ))}
        </ul>

        <button type="submit" className="btn btn-primary">
          Salvar
        </button>
        <button
          type="button"
          className="btn"
          onClick={() => navigate("/atendimentos")}
        >
          Cancelar
        </button>
      </form>
    </div>
  );
}

export default AtendimentoForm;
