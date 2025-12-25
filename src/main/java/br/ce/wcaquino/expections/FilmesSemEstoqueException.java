package br.ce.wcaquino.expections;

public class FilmesSemEstoqueException extends Exception {
    public FilmesSemEstoqueException(String message) {
        super(message);
    }
}
