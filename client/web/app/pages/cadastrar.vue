<script setup lang="ts">
import { api } from '~/services/api'
import type { Produto, TipoProduto } from '~/services/types'

useHead({ title: 'Cadastrar produto · Controle de Estoque' })

const { registrar } = useAtividade()

const codigo = ref('')
const preco = ref('')
const tipoProduto = ref<TipoProduto>('NORMAL')
const estoqueInicial = ref('')
const enviando = ref(false)
const criado = ref<Produto | null>(null)
const erro = ref<{ titulo: string; detalhe: string } | null>(null)

const precoPrevia = computed(() => {
  const v = parseDecimal(preco.value)
  return Number.isNaN(v) ? '—' : formatBRL(v)
})

async function cadastrar() {
  enviando.value = true
  erro.value = null
  criado.value = null
  try {
    const p = await api.cadastrarProduto({ 
    	codigo: parseInteiro(codigo.value), 
	preco: parseDecimal(preco.value),
	tipo: tipoProduto.value,
	estoque: estoqueInicial.value === '' ? undefined : parseInteiro(estoqueInicial.value),
    })
    criado.value = p
    registrar({ tipo: 'cadastro', codigo: p.codigo, quantidade: p.estoque, estoque: p.estoque, valor: p.preco })
    codigo.value = ''
    preco.value = ''
    estoqueInicial.value = ''
    tipoProduto.value =  'NORMAL'
  } catch (e) {
    erro.value = mensagemDeErro(e, codigo.value)
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <PageHeader crumb="Estoque / Produtos" title="Cadastrar produto" description="Se não informar o estoque inicial, o produto é criado com zero." />

  <div class="split">
    <form class="panel split__main" @submit.prevent="cadastrar">
      <div class="panel__head"><h2>Dados do produto</h2><span class="hint">Estoque inicial é opcional</span></div>
      <div class="panel__body form-grid">
        <div>
          <label for="codigo" class="field-label">Código</label>
          <input id="codigo" v-model="codigo" class="input mono" inputmode="numeric" placeholder="ex. 123" required>
          <span class="field-help">Número inteiro, único por produto.</span>
        </div>
        <div>
          <label for="preco" class="field-label">Preço unitário</label>
          <div class="input-prefix">
            <span>R$</span>
            <input id="preco" v-model="preco" class="input mono" inputmode="decimal" placeholder="0,00" required>
          </div>
        </div>
	<div>
  	  <label for="tipo" class="field-label">Tipo</label>
  	  <select id="tipo" v-model="tipo" class="input">
    	    <option value="NORMAL">Normal</option>
    	    <option value="DESTAQUE">Destaque (começa com 10 pontos)</option>
    	    <option value="IMPORTADO">Importado</option>
  	  </select>
	  <span class="field-help">Por padrão, o produto é Normal.</span>
	</div>
        <div>
          <label for="estoque" class="field-label">Estoque inicial</label>
          <input id="estoque" v-model="estoqueInicial" class="input mono" inputmode="numeric" placeholder="0">
          <span class="field-help">Opcional. Se vazio, começa em zero.</span>
        </div>
      </div>
      <div class="panel__foot">
        <NuxtLink to="/" class="btn btn--secondary">Cancelar</NuxtLink>
        <button class="btn btn--primary" type="submit" :disabled="enviando">{{ enviando ? 'Cadastrando…' : 'Cadastrar produto' }}</button>
      </div>
    </form>

    <div class="split__side">
      <section class="panel">
        <div class="panel__head"><h2>Resumo</h2></div>
        <div class="panel__body" style="padding-top:4px;padding-bottom:12px">
          <div class="kv"><span class="kv__label">Código</span><span class="mono">{{ codigo || '—' }}</span></div>
          <div class="kv"><span class="kv__label">Preço</span><span class="mono">{{ precoPrevia }}</span></div>
	  <div class="kv"><span class="kv__label">Tipo</span><span class="mono">{{ tipoProduto }}</span></div>
          <div class="kv"><span class="kv__label">Estoque</span><span class="mono">{{ estoqueInicial || 0 }} un.</span></div>
        </div>
      </section>

      <AlertBox v-if="criado" tipo="sucesso" :titulo="`Produto ${criado.codigo} cadastrado`">
        <p v-if="criado.pontuacao != null">Produto destaque com {{ criado.pontuacao }} pontos.</p>
        <NuxtLink :to="{ path: '/entrada', query: { codigo: criado.codigo } }">Registrar primeira entrada →</NuxtLink>
      </AlertBox>
      <AlertBox v-if="erro" tipo="erro" :titulo="erro.titulo">
        <span>{{ erro.detalhe }}</span>
      </AlertBox>
    </div>
  </div>
</template>
