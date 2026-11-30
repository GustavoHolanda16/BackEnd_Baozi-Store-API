package br.com.uninter.baozistore.controller;

import br.com.uninter.baozistore.dto.PedidoDTO;
import br.com.uninter.baozistore.exception.ResourceNotFoundException;
import br.com.uninter.baozistore.model.Cliente;
import br.com.uninter.baozistore.model.Pedido;
import br.com.uninter.baozistore.model.Produto;
import br.com.uninter.baozistore.repository.ClienteRepository;
import br.com.uninter.baozistore.repository.PedidoRepository;
import br.com.uninter.baozistore.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoController(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    // POST /pedidos → 201 Created | 400 | 404 (cliente/produto inexistente)
    @PostMapping
    @Transactional
    public ResponseEntity<PedidoDTO> criar(@Valid @RequestBody PedidoDTO dto) {
        Pedido pedido = new Pedido();
        preencher(pedido, dto);
        Pedido salvo = pedidoRepository.save(pedido);
        return ResponseEntity.status(HttpStatus.CREATED).body(PedidoDTO.fromEntity(salvo));
    }

    // GET /pedidos → 200 OK
    @GetMapping
    @Transactional(readOnly = true)
    public List<PedidoDTO> listar() {
        return pedidoRepository.findAll().stream().map(PedidoDTO::fromEntity).toList();
    }

    // GET /pedidos/{id} → 200 OK | 404
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public PedidoDTO buscar(@PathVariable Long id) {
        return PedidoDTO.fromEntity(buscarEntidade(id));
    }

    // PUT /pedidos/{id} → 200 OK | 400 | 404
    @PutMapping("/{id}")
    @Transactional
    public PedidoDTO atualizar(@PathVariable Long id, @Valid @RequestBody PedidoDTO dto) {
        Pedido pedido = buscarEntidade(id);
        preencher(pedido, dto);
        return PedidoDTO.fromEntity(pedidoRepository.save(pedido));
    }

    // DELETE /pedidos/{id} → 204 No Content | 404
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pedidoRepository.delete(buscarEntidade(id));
        return ResponseEntity.noContent().build();
    }

    // ---------------- auxiliares ----------------
    private Pedido buscarEntidade(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
    }

    private void preencher(Pedido pedido, PedidoDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", dto.getClienteId()));
        Produto produto = produtoRepository.findById(dto.getProdutoId())
                .orElseThrow(() -> new ResourceNotFoundException("Produto", dto.getProdutoId()));
        pedido.setCliente(cliente);
        pedido.setProduto(produto);
        pedido.setQuantidade(dto.getQuantidade());
    }
}
