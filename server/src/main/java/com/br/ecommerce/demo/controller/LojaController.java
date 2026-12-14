package com.br.ecommerce.demo.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.br.ecommerce.demo.controller.dto.EstoqueResponse;
import com.br.ecommerce.demo.controller.dto.ProdutoRequest;
import com.br.ecommerce.demo.controller.dto.ProdutoResponse;
import com.br.ecommerce.demo.controller.dto.QuantidadeRequest;
import com.br.ecommerce.demo.controller.dto.ReajusteRequest;
import com.br.ecommerce.demo.controller.dto.VendaRequest;
import com.br.ecommerce.demo.controller.dto.VendaResponse;
import com.br.ecommerce.demo.service.ItemVenda;
import com.br.ecommerce.demo.service.LojaService;

@RestController
@RequestMapping("/loja")
public class LojaController {

	private final LojaService service;

	public LojaController(LojaService service) {
		this.service = service;
	}

	@PostMapping("/produto")
	@ResponseStatus(HttpStatus.CREATED)
	public ProdutoResponse cadastrar(@RequestBody ProdutoRequest request) {
		return ProdutoResponse.de(service.cadastrarProduto(request.codigo(), request.preco(), request.tipo(), request.estoque()));
	}

	@GetMapping("/produto")
	public List<ProdutoResponse> listar() {
		return service.listarProdutos().stream().map(ProdutoResponse::de).toList();
	}

	@PutMapping("/produto/reajuste")
	public List<ProdutoResponse> reajustar(@RequestBody ReajusteRequest request) {
		BigDecimal taxa = request == null ? null : request.taxa();
		return service.reajustarImportados(taxa).stream().map(ProdutoResponse::de).toList();
	}

	@PutMapping("/produto/{codigo}/entrada")
	public EstoqueResponse entradaEstoque(@PathVariable Integer codigo, @RequestBody QuantidadeRequest request) {
		Integer quantidade = request == null ? null : request.quantidade();
		return EstoqueResponse.de(service.entradaEstoque(codigo, quantidade));
	}
    
	@PutMapping("/produto/{codigo}/saida")
	public EstoqueResponse saidaEstoque(@PathVariable Integer codigo, @RequestBody QuantidadeRequest request) {
		Integer quantidade = request == null ? null : request.quantidade();
		return EstoqueResponse.de(service.saidaEstoque(codigo, quantidade));
	}
    
	@GetMapping("/produto/{codigo}/estoque")
	public EstoqueResponse consultarEstoque(@PathVariable Integer codigo) {
		return EstoqueResponse.de(service.consultarEstoque(codigo));
	}

	@PostMapping("/venda")
	@ResponseStatus(HttpStatus.CREATED)
	public VendaResponse vender(@RequestBody VendaRequest request) {
		List<ItemVenda> itens = request.itens() == null ? null
				: request.itens().stream()
						.map(i -> i == null ? null : new ItemVenda(i.codigo(), i.quantidade()))
						.toList();
		return VendaResponse.de(service.realizarVenda(itens));
	}

}
