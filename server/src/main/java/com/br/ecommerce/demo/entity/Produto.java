package com.br.ecommerce.demo.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class Produto {

	public static final int PONTUACAO_INICIAL = 10;
	public static final int UNIDADES_POR_PONTO = 10;

	@Id
	private Integer codigo;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal preco;

	@Column(nullable = false)
	private int estoque;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TipoProduto tipo = TipoProduto.NORMAL;

	/** Só é preenchida para produtos DESTAQUE. */
	private Integer pontuacao;

	protected Produto() {
	}

	public Produto(int codigo, BigDecimal preco) {
		this(codigo, preco, TipoProduto.NORMAL);
	}

	public Produto(int codigo, BigDecimal preco, TipoProduto tipo) {
		this(codigo, preco, tipo, 0);
	}

	public Produto(int codigo, BigDecimal preco, TipoProduto tipo, int estoque) {
		this.codigo = codigo;
		this.preco = preco;
		this.estoque = estoque;
		this.tipo = tipo == null ? TipoProduto.NORMAL : tipo;
		if (this.tipo == TipoProduto.DESTAQUE) {
			this.pontuacao = PONTUACAO_INICIAL;
		}
	}

	public int getCodigo() {
		return codigo;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public int getEstoque() {
		return estoque;
	}

	public TipoProduto getTipo() {
		return tipo;
	}

	public Integer getPontuacao() {
		return pontuacao;
	}

	public void adicionarEstoque(int quantidade) {
		this.estoque += quantidade;
	}

	public void removerEstoque(int quantidade) {
		this.estoque -= quantidade;
	}

	/** Chamado pela venda: produto destaque ganha 1 ponto a cada 10 unidades vendidas. */
	public void registrarVenda(int quantidade) {
		if (tipo == TipoProduto.DESTAQUE) {
			pontuacao += quantidade / UNIDADES_POR_PONTO;
		}
	}

	/** Reajuste percentual, só vale para produto IMPORTADO. */
	public void reajustarPreco(BigDecimal taxaPercentual) {
		if (tipo != TipoProduto.IMPORTADO) {
			return;
		}
		BigDecimal fator = BigDecimal.ONE.add(taxaPercentual.movePointLeft(2));
		this.preco = preco.multiply(fator).setScale(2, RoundingMode.HALF_UP);
	}

}
