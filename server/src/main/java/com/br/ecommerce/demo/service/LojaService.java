package com.br.ecommerce.demo.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.entity.TipoProduto;
import com.br.ecommerce.demo.exception.DadoInvalidoException;
import com.br.ecommerce.demo.exception.EstoqueInsuficienteException;
import com.br.ecommerce.demo.exception.ProdutoJaExisteException;
import com.br.ecommerce.demo.exception.ProdutoNaoEncontradoException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

@Service
public class LojaService {

	private final ProdutoRepository repository;

	public LojaService(ProdutoRepository repository) {
		this.repository = repository;
	}

	@Transactional
	public synchronized Produto cadastrarProduto(Integer codigo, BigDecimal preco) {
	    	return cadastrarProduto(codigo, preco, null);

	}

	@Transactional
	public synchronized Produto cadastrarProduto(Integer codigo, BigDecimal preco, TipoProduto tipo) {
		return cadastrarProduto(codigo, preco, tipo, null);
	}

	@Transactional
	public synchronized Produto cadastrarProduto(Integer codigo, BigDecimal preco, TipoProduto tipo, Integer estoque) {
		if (codigo == null) {
			throw new DadoInvalidoException("O código é obrigatório");
		}
		if (preco == null) {
			throw new DadoInvalidoException("O preço é obrigatório");
		}
		if (preco.signum() < 0) {
			throw new DadoInvalidoException("O preço não pode ser negativo");
		}
		if (estoque != null && estoque < 0) {
			throw new DadoInvalidoException("O estoque inicial não pode ser negativo");
		}
		if (repository.existsById(codigo)) {
			throw new ProdutoJaExisteException(codigo);
		}
		return repository.save(new Produto(codigo, preco, tipo, estoque == null ? 0 : estoque));
	}

	@Transactional(readOnly = true)
	public List<Produto> listarProdutos() {
		return repository.findAll(Sort.by("codigo"));
	}

	/** Aplica a taxa percentual a todos os produtos importados e devolve só eles. */
	@Transactional
	public synchronized List<Produto> reajustarImportados(BigDecimal taxa) {
		if (taxa == null) {
			throw new DadoInvalidoException("A taxa é obrigatória");
		}
		if (taxa.compareTo(BigDecimal.valueOf(-100)) <= 0) {
			// Desconto até ficar de graça, não mais.
			throw new DadoInvalidoException("A taxa deve ser maior que -100%");
		}
		List<Produto> importados = listarProdutos().stream()
				.filter(p -> p.getTipo() == TipoProduto.IMPORTADO)
				.toList();
		importados.forEach(p -> p.reajustarPreco(taxa));
		repository.saveAll(importados);
		return importados;
	}

	@Transactional(readOnly = true)
	public Produto consultarEstoque(Integer codigo) {
		if (codigo == null) {
			throw new DadoInvalidoException("O código é obrigatório");
		}
		return repository.findById(codigo)
				.orElseThrow(() -> new ProdutoNaoEncontradoException(codigo));
	}

	/**
	 * Realiza uma venda com vários itens. Todos os itens são validados antes de
	 * qualquer alteração: se um deles for inválido, nenhum estoque é alterado.
	 */
	@Transactional
	public synchronized Venda realizarVenda(List<ItemVenda> itens) {
		validarCampos(itens);
		Map<Integer, Produto> produtos = buscarProdutos(itens);
		validarEstoque(itens, produtos);
		return darBaixa(itens, produtos);
	}

	private void validarCampos(List<ItemVenda> itens) {
		if (itens == null || itens.isEmpty()) {
			throw new DadoInvalidoException("A venda deve ter ao menos um item");
		}
		for (int i = 0; i < itens.size(); i++) {
			ItemVenda item = itens.get(i);
			if (item == null || item.codigo() == null) {
				throw new DadoInvalidoException("Item " + (i + 1) + ": o código é obrigatório");
			}
			if (item.quantidade() == null || item.quantidade() <= 0) {
				throw new DadoInvalidoException("Item " + (i + 1) + ": a quantidade deve ser um inteiro maior que zero");
			}
		}
	}

	private Map<Integer, Produto> buscarProdutos(List<ItemVenda> itens) {
		Map<Integer, Produto> produtos = new LinkedHashMap<>();
		for (ItemVenda item : itens) {
			produtos.computeIfAbsent(item.codigo(),
					codigo -> repository.findById(codigo).orElseThrow(() -> new ProdutoNaoEncontradoException(codigo)));
		}
		return produtos;
	}

	/** Soma as quantidades por produto, para o caso de o mesmo código aparecer em mais de um item. */
	private Map<Integer, Long> somarPorProduto(List<ItemVenda> itens) {
		Map<Integer, Long> pedidoPorCodigo = new LinkedHashMap<>();
		for (ItemVenda item : itens) {
			pedidoPorCodigo.merge(item.codigo(), (long) item.quantidade(), Long::sum);
		}
		return pedidoPorCodigo;
	}

	private void validarEstoque(List<ItemVenda> itens, Map<Integer, Produto> produtos) {
		somarPorProduto(itens).forEach((codigo, pedido) -> {
			int disponivel = produtos.get(codigo).getEstoque();
			if (pedido > disponivel) {
				throw new EstoqueInsuficienteException(codigo);
			}
		});
	}

	private Venda darBaixa(List<ItemVenda> itens, Map<Integer, Produto> produtos) {
		List<ItemVendido> vendidos = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;
		for (ItemVenda item : itens) {
			Produto produto = produtos.get(item.codigo());
			produto.removerEstoque(item.quantidade());
			BigDecimal subtotal = produto.getPreco().multiply(BigDecimal.valueOf(item.quantidade()));
			total = total.add(subtotal);
			vendidos.add(new ItemVendido(produto.getCodigo(), item.quantidade(), subtotal, produto.getEstoque()));
		}
		// Para produtos DESTAQUE (pontuação)
		somarPorProduto(itens).forEach((codigo, qtd) -> produtos.get(codigo).registrarVenda(qtd.intValue()));
		repository.saveAll(produtos.values());
		return new Venda(total, vendidos);
	}

	@Transactional
  public synchronized Produto entradaEstoque(Integer codigo, Integer quantidade) {
      if (codigo == null) {
          throw new DadoInvalidoException("O código é obrigatório");
      }
      if (quantidade == null || quantidade <= 0) {
          throw new DadoInvalidoException("A quantidade deve ser um inteiro maior que zero");
      }
      Produto produto = repository.findById(codigo)
              .orElseThrow(() -> new ProdutoNaoEncontradoException(codigo));
      produto.adicionarEstoque(quantidade);
      return repository.save(produto);
    }

    @Transactional
    public synchronized Produto saidaEstoque(Integer codigo, Integer quantidade) {
        if (codigo == null) {
            throw new DadoInvalidoException("O código é obrigatório");
        }
        if (quantidade == null || quantidade <= 0) {
            throw new DadoInvalidoException("A quantidade deve ser um inteiro maior que zero");
        }
        Produto produto = repository.findById(codigo)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(codigo));
        if (quantidade > produto.getEstoque()) {
            throw new EstoqueInsuficienteException(codigo);
        }
        produto.removerEstoque(quantidade);
        return repository.save(produto);
    }

}
