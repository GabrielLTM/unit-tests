package br.ce.wcaquino.servicos;

import br.ce.wcaquino.daos.LocacaoDAO;
import br.ce.wcaquino.daos.LocacaoDAOFake;
import br.ce.wcaquino.entidades.Filme;
import br.ce.wcaquino.entidades.Locacao;
import br.ce.wcaquino.entidades.Usuario;
import br.ce.wcaquino.expections.FilmesSemEstoqueException;
import br.ce.wcaquino.expections.LocadoraException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;
import org.junit.runners.Parameterized.Parameter;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

@RunWith(Parameterized.class)
public class CalculoValorLocacaoTest {

    @Parameter
    public List<Filme> filmes;

    @Parameter(value = 1)
    public Double valorLocacao;

    @Parameter(value = 2)
    public String cenario;

    @Mock
    private LocacaoDAO dao;

    @Mock
    private SPCService spc;

    @InjectMocks
    private LocacaoService service;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    private static Filme filme1 = new Filme("Star Wars", 2, 4.0);
    private static Filme filme2 = new Filme("Harry Potter", 1, 4.0);
    private static Filme filme3 = new Filme("Matrix", 3, 4.0);
    private static Filme filme4 = new Filme("Star Wars: Episodio IV - A Nova Era", 1, 4.0);
    private static Filme filme5 = new Filme("Ilha do medo", 1, 4.0);
    private static Filme filme6 = new Filme("Até o ultimo homem", 1, 4.0);
    private static Filme filme7 = new Filme("O Senhor dos Aneis", 1, 4.0);

    @Parameters(name = "{2}")
    public static Collection<Object[]> getParametros() {
        return Arrays.asList(new Object[][]{
                {Arrays.asList(filme1, filme2, filme3), 11.0, "3 Filmes: 25%"},
                {Arrays.asList(filme1, filme2, filme3, filme4), 13.0, "4 Filmes: 50%"},
                {Arrays.asList(filme1, filme2, filme3, filme4, filme5), 14.0, "5 Filmes: 75%"},
                {Arrays.asList(filme1, filme2, filme3, filme4, filme5, filme6), 14.0, "6 Filmes: 100%"},
                {Arrays.asList(filme1, filme2, filme3, filme4, filme5, filme6, filme7), 18.0,  "7 Filmes: Sem desconto"},
        });
    }

    @Test
    public void deveCalcularValorLocacaoConsiderandoDescontos() throws LocadoraException, FilmesSemEstoqueException {
        // cenario
        Usuario usuario = new Usuario("William");

        // acao
        Locacao resultado = service.alugarFilme(usuario, filmes);

        // verificacao
        //4+4+3+2+1=14
        assertThat(resultado.getValor(), is(valorLocacao));
    }
}
