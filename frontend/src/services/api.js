import axios from "axios";

function resolveApiUrl() {
  const raw = process.env.REACT_APP_API_URL;
  if (!raw) return "http://localhost:8080/api";
  let url = raw.trim();
  if (!/^https?:\/\//i.test(url)) {
    url = `https://${url}`;
  }
  url = url.replace(/\/+$/, "");
  if (!/\/api$/i.test(url)) {
    url = `${url}/api`;
  }
  return url;
}

const API_URL = resolveApiUrl();

const api = axios.create({
  baseURL: API_URL,
  headers: { "Content-Type": "application/json" },
});

export const profissionalService = {
  listar: () => api.get("/profissionais"),
  buscar: (id) => api.get(`/profissionais/${id}`),
  criar: (data) => api.post("/profissionais", data),
  atualizar: (id, data) => api.put(`/profissionais/${id}`, data),
  deletar: (id) => api.delete(`/profissionais/${id}`),
  buscarPorNome: (nome) => api.get(`/profissionais/buscar?nome=${nome}`),
  buscarPorCategoria: (categoria) =>
    api.get(`/profissionais/categoria/${categoria}`),
};

export const atendimentoService = {
  listar: () => api.get("/atendimentos"),
  buscar: (id) => api.get(`/atendimentos/${id}`),
  criar: (data) => api.post("/atendimentos", data),
  atualizar: (id, data) => api.put(`/atendimentos/${id}`, data),
  deletar: (id) => api.delete(`/atendimentos/${id}`),
  buscarPorData: (data) => api.get(`/atendimentos/data/${data}`),
  buscarPorProfissional: (profissionalId) =>
    api.get(`/atendimentos/profissional/${profissionalId}`),
  adicionarReceita: (id, receita) =>
    api.post(`/atendimentos/${id}/receitas`, receita),
  adicionarExame: (id, exame) => api.post(`/atendimentos/${id}/exames`, exame),
};

export const exameService = {
  listar: () => api.get("/exames"),
  buscar: (id) => api.get(`/exames/${id}`),
  atualizar: (id, data) => api.put(`/exames/${id}`, data),
  deletar: (id) => api.delete(`/exames/${id}`),
  buscarPorAtendimento: (atendimentoId) =>
    api.get(`/exames/atendimento/${atendimentoId}`),
};

export default api;
