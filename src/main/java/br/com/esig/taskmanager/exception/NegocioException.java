package br.com.esig.taskmanager.exception;

/**
 * Exceção customizada para erros de regra de negócio.
 * Estende RuntimeException para não precisar de try/catch em todo lugar (Unchecked Exception).
 */
public class NegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NegocioException(String mensagem) {
        super(mensagem);
    }
}