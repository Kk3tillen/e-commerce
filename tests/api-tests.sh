#!/bin/bash
# Testes simples da API da loja com curl.
# Uso: ./tests/api-tests.sh http://localhost:8080

if [ -z "$1" ]; then
  echo "Uso: $0 <url-base>   (ex.: $0 http://localhost:8080)"
  exit 1
fi

URL="$1"

# Códigos novos a cada execução (o H2 grava em arquivo).
# Base do relógio + um número aleatório, para duas execuções no mesmo segundo não colidirem.
A=$(( $(date +%s) % 1000000 * 1000 + RANDOM % 1000 ))
B=$((A + 1000000000))

PASSOU=0
FALHOU=0
STATUS=""
CORPO=""

# Chama a API: chamar METODO CAMINHO [JSON]
# Guarda o status em $STATUS e o corpo em $CORPO
chamar() {
  local metodo="$1" caminho="$2" json="$3"
  local resp
  if [ -n "$json" ]; then
    resp=$(curl -s --max-time 10 -w '\n%{http_code}' -X "$metodo" \
      -H 'Content-Type: application/json' -d "$json" "$URL$caminho")
  else
    resp=$(curl -s --max-time 10 -w '\n%{http_code}' -X "$metodo" "$URL$caminho")
  fi
  STATUS=$(echo "$resp" | tail -n 1)
  CORPO=$(echo "$resp" | sed '$d')
}

# Confere o status e (opcional) um trecho do corpo
# checar NOME STATUS_ESPERADO [TRECHO]
checar() {
  local nome="$1" esperado="$2" trecho="$3"
  if [ "$STATUS" != "$esperado" ]; then
    echo "FALHOU: $nome (status $STATUS, esperado $esperado) $CORPO"
    FALHOU=$((FALHOU + 1))
  elif [ -n "$trecho" ] && [[ "$CORPO" != *"$trecho"* ]]; then
    echo "FALHOU: $nome (corpo sem '$trecho') $CORPO"
    FALHOU=$((FALHOU + 1))
  else
    echo "PASSOU: $nome"
    PASSOU=$((PASSOU + 1))
  fi
}

echo "Testando $URL (produtos $A e $B)"

# Cadastro
chamar POST /loja/produto "{\"codigo\":$A,\"preco\":10.50}"
checar "cadastro de produto" 201 "\"codigo\":$A"

chamar POST /loja/produto "{\"codigo\":$B,\"preco\":2.00}"
checar "cadastro do segundo produto" 201 "\"codigo\":$B"

chamar POST /loja/produto "{\"codigo\":$A,\"preco\":10.50}"
checar "cadastro repetido" 409 "Já existe produto com o código $A"

# Listagem
chamar GET /loja/produto
checar "listagem de produtos" 200 "\"codigo\":$A"

# Estoque começa em zero
chamar GET /loja/produto/$A/estoque
checar "consulta de estoque inicial" 200 "\"estoque\":0"

# Entrada
chamar PUT /loja/produto/$A/entrada '{"quantidade":10}'
checar "entrada de estoque" 200 "\"estoque\":10"

chamar PUT /loja/produto/$B/entrada '{"quantidade":5}'
checar "entrada no segundo produto" 200 "\"estoque\":5"

# Saída
chamar PUT /loja/produto/$A/saida '{"quantidade":3}'
checar "saída de estoque" 200 "\"estoque\":7"

chamar PUT /loja/produto/$A/saida '{"quantidade":100}'
checar "saída maior que o estoque" 409 "Estoque insuficiente para o produto $A"

chamar GET /loja/produto/$A/estoque
checar "estoque não mudou após saída recusada" 200 "\"estoque\":7"

# Venda: 2 x 10.50 + 3 x 2.00 = 27.00
chamar POST /loja/venda "{\"itens\":[{\"codigo\":$A,\"quantidade\":2},{\"codigo\":$B,\"quantidade\":3}]}"
checar "venda com dois itens" 201 "\"total\":27.00"

chamar GET /loja/produto/$A/estoque
checar "estoque do produto A após a venda" 200 "\"estoque\":5"

chamar GET /loja/produto/$B/estoque
checar "estoque do produto B após a venda" 200 "\"estoque\":2"

# Venda maior que o estoque
chamar POST /loja/venda "{\"itens\":[{\"codigo\":$B,\"quantidade\":50}]}"
checar "venda com estoque insuficiente" 409 "Estoque insuficiente para o produto $B"

# Produto novo com estoque 8, como no cenário da especificação
C=$((A + 500000000))

chamar POST /loja/produto "{\"codigo\":$C,\"preco\":10.00}"
checar "cadastro do produto do hotfix" 201 "\"codigo\":$C"

chamar PUT /loja/produto/$C/entrada '{"quantidade":8}'
checar "entrada de 8 unidades no produto do hotfix" 200 "\"estoque\":8"

# 5 + 5 = 10 unidades, mas só há 8: tem que ser recusada e nada pode mudar
chamar POST /loja/venda "{\"itens\":[{\"codigo\":$C,\"quantidade\":5},{\"codigo\":$C,\"quantidade\":5}]}"
checar "venda com produto repetido acima do estoque" 409 "Estoque insuficiente para o produto $C"

chamar GET /loja/produto/$C/estoque
checar "estoque não mudou após a venda com produto repetido" 200 "\"estoque\":8"

# 3 + 4 = 7 unidades: cabe no estoque, então a venda passa e baixa tudo
chamar POST /loja/venda "{\"itens\":[{\"codigo\":$C,\"quantidade\":3},{\"codigo\":$C,\"quantidade\":4}]}"
checar "venda com produto repetido dentro do estoque" 201 "\"total\":70.00"

chamar GET /loja/produto/$C/estoque
checar "estoque após venda com produto repetido" 200 "\"estoque\":1"

# Produto que não existe
chamar GET /loja/produto/0/estoque
checar "consulta de produto inexistente" 404 "Produto não encontrado"

echo
echo "Resumo: $PASSOU passaram, $FALHOU falharam"

if [ "$FALHOU" -gt 0 ]; then
  exit 1
fi
exit 0
