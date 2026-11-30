package br.com.uninter.baozistore.exception;

/** Lançada quando uma regra de negócio impede a operação → HTTP 409 (Conflict). */
public class BusinessException extends RuntimeException {

    public BusinessException(String mensagem) {
        super(mensagem);
    }
}
