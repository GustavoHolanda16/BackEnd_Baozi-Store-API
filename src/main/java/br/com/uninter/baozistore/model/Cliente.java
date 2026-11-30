package br.com.uninter.baozistore.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "clientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
    @Column(nullable = false, length = 150)
    private String nome;

    /** Data de cadastro. Se não for enviada no POST, assume a data de hoje. */
    @PastOrPresent(message = "clienteDesde não pode ser uma data futura")
    @Column(name = "cliente_desde", nullable = false)
    private LocalDate clienteDesde;

    @PrePersist
    void prePersist() {
        if (clienteDesde == null) {
            clienteDesde = LocalDate.now();
        }
    }
}
