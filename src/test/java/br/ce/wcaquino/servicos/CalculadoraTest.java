package br.ce.wcaquino.servicos;

import br.ce.wcaquino.expections.NaoPodeDividirPorZeroException;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CalculadoraTest {

    private Calculadora calculadora;

    @Before
    public void setUp() {
        calculadora = new Calculadora();
    }

    @Test
    public void deveSomarDoisValores() {
        // cenario
        int a = 5;
        int b = 3;
        // acao
        int resultado = calculadora.somar(a, b);

        // verificacao
        assertEquals(8, resultado);
    }

    @Test
    public void deveSubtrairDoisValores() {

        // cenario
        int a = 5;
        int b = 3;

        // acao
        int resultado = calculadora.subtrair(a, b);

        // verificacao
        assertEquals(2, resultado);
    }

    @Test
    public void deveMultiplicarDoisValores() {
        // cenario
        int a = 5;
        int b = 3;

        int resultado = calculadora.multiplicar(a, b);

        assertEquals(15, resultado);
    }

    @Test
    public void deveDividirDoisValores() throws NaoPodeDividirPorZeroException {
        // cenario
        int a = 10;
        int b = 2;

        int resultado;

        resultado = calculadora.dividir(a, b);

        assertEquals(5, resultado);
    }

    @Test(expected = NaoPodeDividirPorZeroException.class)
    public void deveLancarExcecaoAoDividirPorZero() throws NaoPodeDividirPorZeroException{
        // cenario
        int a = 10;
        int b = 0;
        Calculadora calculadora = new Calculadora();

        calculadora.dividir(a, b);
    }

    @Test
    public void deveDividir() {
        String a = "6";
        String b = "3";

        int resultado = calculadora.divide(a,b);

        assertEquals(2, resultado);
    }
}
