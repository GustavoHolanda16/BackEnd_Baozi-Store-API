package br.com.uninter.baozistore.exception;

/** Lançada quando um recurso (cliente, produto ou pedido) não existe → HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String recurso, Long id) {
        super(recurso + " com id " + id + " não encontrado");
    }
}
