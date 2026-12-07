package com.portotec.exception;

/**
 * Pedido bem formado que a regra de negocio recusa.
 *
 * Separado de RecursoNaoEncontrado de proposito: o cliente da API precisa
 * distinguir "nao existe" de "existe mas nao pode". Vira 422.
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
