import React, { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { profissionalService } from "../services/api";

function ProfissionalList() {
  const [profissionais, setProfissionais] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filtroNome, setFiltroNome] = useState("");
  const [filtroCategoria, setFiltroCategoria] = useState("");

  useEffect(() => {
    carregarProfissionais();
  }, []);

  const carregarProfissionais = async () => {
    try {
      const response = await profissionalService.listar();
      setProfissionais(response.data);
    } catch (error) {
      console.error("Erro ao carregar profissionais:", error);
    } finally {
      setLoading(false);
    }
  };

  const deletar = async (id) => {
    if (window.confirm("Tem certeza que deseja excluir este profissional?")) {
      try {
        await profissionalService.deletar(id);
        carregarProfissionais();
      } catch (error) {
        console.error("Erro ao deletar profissional:", error);
      }
    }
  };

  const handleFiltro = async () => {
    try {
      let response;
      if (filtroNome) {
        response = await profissionalService.buscarPorNome(filtroNome);
      } else if (filtroCategoria) {
        response =
          await profissionalService.buscarPorCategoria(filtroCategoria);
      } else {
        response = await profissionalService.listar();
      }
      setProfissionais(response.data);
    } catch (error) {
      console.error("Erro ao filtrar profissionais:", error);
    }
  };

  const getBadgeCategoria = (categoria) => {
    const map = {
      MEDICO: "badge-medico",
      FISIOTERAPEUTA: "badge-fisioterapeuta",
      PSICOLOGO: "badge-psicologo",
    };
    return `badge ${map[categoria] || ""}`;
  };

  if (loading) return <p>Carregando...</p>;

  return (
    <div>
      <div className="header">
        <h2>👨‍⚕️ Profissionais</h2>
        <Link to="/profissionais/novo" className="btn btn-primary">
          + Novo Profissional
        </Link>
      </div>

      <div
        style={{
          display: "flex",
          gap: "12px",
          marginBottom: "18px",
          flexWrap: "wrap",
        }}
      >
        <input
          type="text"
          placeholder="Buscar por nome..."
          value={filtroNome}
          onChange={(e) => setFiltroNome(e.target.value)}
          style={{
            padding: "8px 12px",
            borderRadius: "8px",
            border: "1px solid #d6d9e6",
          }}
        />
        <select
          value={filtroCategoria}
          onChange={(e) => setFiltroCategoria(e.target.value)}
          style={{
            padding: "8px 12px",
            borderRadius: "8px",
            border: "1px solid #d6d9e6",
          }}
        >
          <option value="">Todas categorias</option>
          <option value="MEDICO">Médico</option>
          <option value="FISIOTERAPEUTA">Fisioterapeuta</option>
          <option value="PSICOLOGO">Psicólogo</option>
        </select>
        <button className="btn btn-primary" onClick={handleFiltro}>
          Filtrar
        </button>
        <button
          className="btn"
          onClick={() => {
            setFiltroNome("");
            setFiltroCategoria("");
            carregarProfissionais();
          }}
        >
          Limpar
        </button>
      </div>

      <table className="table">
        <thead>
          <tr>
            <th>Nome</th>
            <th>Telefone</th>
            <th>Endereço</th>
            <th>Categoria</th>
            <th>Ações</th>
          </tr>
        </thead>
        <tbody>
          {profissionais.map((p) => (
            <tr key={p.id}>
              <td>{p.nome}</td>
              <td>{p.telefone}</td>
              <td>{p.endereco}</td>
              <td>
                {(p.categorias || []).map((c) => (
                  <span
                    key={c}
                    className={getBadgeCategoria(c)}
                    style={{ marginRight: "4px" }}
                  >
                    {c}
                  </span>
                ))}
              </td>
              <td>
                <Link
                  to={`/profissionais/editar/${p.id}`}
                  className="btn btn-sm"
                >
                  Editar
                </Link>
                <button
                  onClick={() => deletar(p.id)}
                  className="btn btn-danger btn-sm"
                >
                  Excluir
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {profissionais.length === 0 && (
        <p className="empty">Nenhum profissional cadastrado.</p>
      )}
    </div>
  );
}

export default ProfissionalList;
