import type { EstoqueResposta, ItemVenda, Produto, TipoProduto, VendaResposta } from './types'

const base = () => useRuntimeConfig().public.apiBase as string

const naoImplementado = (endpoint: string): never => {
  throw new Error(`Endpoint ainda não implementado: ${endpoint}`)
}

export const api = {
  async cadastrarProduto(body: { codigo: number; preco: number; tipo?: TipoProduto; estoque?: number }): Promise<Produto> {
    return $fetch<Produto>('/loja/produto', { baseURL: base(), method: 'POST', body })
  },

  async listarProdutos(): Promise<Produto[]> {
    return $fetch<Produto[]>('/loja/produto', { baseURL: base() })
  },

  async reajustarImportados(taxa: number): Promise<Produto[]> {
    return $fetch<Produto[]>('/loja/produto/reajuste', { baseURL: base(), method: 'PUT', body: { taxa } })
  },

  async consultarEstoque(codigo: number): Promise<EstoqueResposta> {
    return $fetch<EstoqueResposta>(`/loja/produto/${codigo}/estoque`, { baseURL: base() })
  },

  async entradaEstoque(codigo: number, quantidade: number): Promise<EstoqueResposta> {
    return $fetch<EstoqueResposta>(`/loja/produto/${codigo}/entrada`, { baseURL: base(), method: 'PUT', body: { quantidade } })
  },

  async saidaEstoque(codigo: number, quantidade: number): Promise<EstoqueResposta> {
    return $fetch<EstoqueResposta>(`/loja/produto/${codigo}/saida`, { baseURL: base(), method: 'PUT', body: { quantidade } })
  },

  async venda(itens: ItemVenda[]): Promise<VendaResposta> {
    return $fetch<VendaResposta>('/loja/venda', { baseURL: base(), method: 'POST', body: { itens } })
  },
}
