package br.com.uninter.baozistore.dto;

import br.com.uninter.baozistore.model.Pedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO usado na entrada e saída dos endpoints de Pedido.
 * Trabalha só com os IDs (clienteId, produtoId), o que evita
 * serialização circular / LazyInitializationException ao gerar o JSON.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDTO {

    private Long id;

    @NotNull(message = "clienteId é obrigatório")
    private Long clienteId;

    @NotNull(message = "produtoId é obrigatório")
    private Long produtoId;

    @NotNull(message = "A quantidade é obrigatória")
    @Positive(message = "A quantidade deve ser maior que zero")
    private Integer quantidade;

    public static PedidoDTO fromEntity(Pedido pedido) {
        return new PedidoDTO(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getProduto().getId(),
                pedido.getQuantidade());
    }
}
