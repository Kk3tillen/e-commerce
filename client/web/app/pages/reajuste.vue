<script setup lang="ts">
import { api } from '~/services/api'
import type { Produto } from '~/services/types'

useHead({ title: 'Reajuste de preços · Controle de Estoque' })

const taxa = ref('')
const enviando = ref(false)
const reajustados = ref<Produto[] | null>(null)
const erro = ref<{ titulo: string; detalhe: string } | null>(null)

async function reajustar() {
  erro.value = null
  reajustados.value = null
  const valor = parseDecimal(taxa.value)
  if (Number.isNaN(valor)) {
    erro.value = { titulo: 'Taxa inválida', detalhe: 'Informe um número maior ou igual a zero, por exemplo 10,5.' }
    return
  }
  enviando.value = true
  try {
    reajustados.value = await api.reajustarImportados(valor)
    taxa.value = ''
  } catch (e) {
    erro.value = mensagemDeErro(e)
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <PageHeader crumb="Estoque / Produtos" title="Reajustar preços" description="Aplica uma taxa percentual a todos os produtos importados." />

  <div class="split">
    <form class="panel split__main" @submit.prevent="reajustar">
      <div class="panel__head"><h2>Reajuste</h2><span class="hint">Só afeta produtos do tipo Importado</span></div>
      <div class="panel__body form-grid">
        <div>
          <label for="taxa" class="field-label">Taxa de reajuste</label>
          <div class="input-prefix">
            <span>%</span>
            <input id="taxa" v-model="taxa" class="input mono" inputmode="decimal" placeholder="10,5" required>
          </div>
          <span class="field-help">Ex.: 10,5 aumenta o preço em 10,5%.</span>
        </div>
      </div>
      <div class="panel__foot">
        <NuxtLink to="/" class="btn btn--secondary">Cancelar</NuxtLink>
        <button class="btn btn--primary" type="submit" :disabled="enviando">{{ enviando ? 'Aplicando…' : 'Aplicar reajuste' }}</button>
      </div>
    </form>

    <div class="split__side">
      <AlertBox v-if="reajustados" tipo="sucesso" :titulo="`${reajustados.length} produto(s) importado(s) reajustado(s)`" />
      <AlertBox v-if="erro" tipo="erro" :titulo="erro.titulo">
        <span>{{ erro.detalhe }}</span>
      </AlertBox>
    </div>
  </div>

  <section v-if="reajustados" class="panel">
    <div class="panel__head"><h2>Produtos importados</h2><span class="hint">Preços após o reajuste</span></div>
    <div v-if="reajustados.length" class="table-wrap">
      <table>
        <thead>
          <tr><th>Código</th><th class="num">Novo preço</th><th class="num">Estoque</th></tr>
        </thead>
        <tbody>
          <tr v-for="p in reajustados" :key="p.codigo">
            <td class="mono">{{ p.codigo }}</td>
            <td class="num">{{ formatBRL(p.preco) }}</td>
            <td class="num">{{ p.estoque }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <p v-else class="empty">Não há produtos importados cadastrados.</p>
  </section>
</template>
