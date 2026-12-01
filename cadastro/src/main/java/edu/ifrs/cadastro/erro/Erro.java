package edu.ifrs.cadastro.erro;

/** Formato padrão das respostas de erro da API.*/

public record Erro(int status, String mensagem) {
}