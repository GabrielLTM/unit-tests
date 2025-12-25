package br.ce.wcaquino.servicos;

import br.ce.wcaquino.daos.LocacaoDAO;
import br.ce.wcaquino.entidades.Filme;
import br.ce.wcaquino.entidades.Locacao;
import br.ce.wcaquino.entidades.Usuario;
import br.ce.wcaquino.expections.FilmesSemEstoqueException;
import br.ce.wcaquino.expections.LocadoraException;
import br.ce.wcaquino.utils.DataUtils;
import org.junit.*;
import org.junit.rules.ErrorCollector;
import org.junit.rules.ExpectedException;
import org.mockito.*;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static br.ce.wcaquino.servicos.builder.FilmeBuilder.umFilme;
import static br.ce.wcaquino.servicos.builder.FilmeBuilder.umFilmeSemEstoque;
import static br.ce.wcaquino.servicos.builder.LocacaoBuilder.umLocacao;
import static br.ce.wcaquino.servicos.builder.UsuarioBuilder.umUsuario;
import static br.ce.wcaquino.servicos.matcher.MatchersProprios.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class LocacaoServiceTest {

    @InjectMocks
    private LocacaoService service;

    @Mock
    private SPCService spc;

    @Mock
    private LocacaoDAO dao;

    @Mock
    private EmailService emailService;
    @Rule
    public ErrorCollector error = new ErrorCollector();

    @Rule
    public ExpectedException exception = ExpectedException.none();

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void deveAlugarFilme() throws Exception {
        Assume.assumeFalse(DataUtils.verificarDiaSemana(new Date(), Calendar.SATURDAY));
        //cenario
        Usuario usuario = umUsuario().agora();
        Filme filme = umFilme().comValor(5.0).agora();
        Locacao locacao = service.alugarFilme(usuario, Arrays.asList(filme));

        //verificacao
        error.checkThat(locacao.getValor(), is(5.0));
        error.checkThat(locacao.getValor(), is(not(4.0)));
        error.checkThat(locacao.getDataLocacao(), ehHoje());
        error.checkThat(locacao.getDataRetorno(), ehHojeComDiferencaDeDias(1));

    }

    @Test(expected = FilmesSemEstoqueException.class)
    public void deveLancarExcecaoAoAlugarFilmeSemEstoque() throws Exception {
        //cenario
        Usuario usuario = umUsuario().agora();
        Filme filme = umFilmeSemEstoque().agora();
        Filme filme1 = umFilmeSemEstoque().agora();
        List<Filme> filmes = Arrays.asList(filme, filme1);

        service.alugarFilme(usuario, filmes);
    }

    @Test
    public void naoDeveAlugarFilmeSemUsuario() throws FilmesSemEstoqueException {
        //cenario
        Filme filme = umFilme().agora();
        Filme filme1 = umFilme().agora();
        List<Filme> filmes = Arrays.asList(filme, filme1);
        Usuario usuario = umUsuario().agora();


        try {
            service.alugarFilme(null, filmes);
            Assert.fail();
        } catch (LocadoraException e) {
            e.printStackTrace();
            assertThat(e.getMessage(), is("Usuario vazio"));
        }
    }

    @Test
    public void naoDeveAlugarFilmeSemFilme() throws FilmesSemEstoqueException {
        //cenario
        Usuario usuario = umUsuario().agora();

        try {
            service.alugarFilme(usuario, null);
            Assert.fail();
        } catch (LocadoraException e) {
            e.printStackTrace();
            assertThat(e.getMessage(), is("Filme vazio"));
        }

    }


    @Test
    public void devePagar75PctNoFilme3() throws LocadoraException, FilmesSemEstoqueException {

        // cenario
        Usuario usuario = umUsuario().agora();
        List<Filme> filmes =
                Arrays.asList(umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora()
                );

        // acao
        Locacao resultado = service.alugarFilme(usuario, filmes);

        // verificacao
        //4+4+3=11
        assertThat(resultado.getValor(), is(11.0));
    }

    @Test
    public void devePagar50PctNoFilme4() throws LocadoraException, FilmesSemEstoqueException {
        // cenario
        Usuario usuario = umUsuario().agora();
        List<Filme> filmes =
                Arrays.asList(umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora()
                );
        // acao
        Locacao resultado = service.alugarFilme(usuario, filmes);

        // verificacao
        //4+4+3+2=13
        assertThat(resultado.getValor(), is(13.0));
    }

    @Test
    public void devePagar25PctNoFilme5() throws LocadoraException, FilmesSemEstoqueException {
        // cenario
        Usuario usuario = umUsuario().agora();
        List<Filme> filmes =
                Arrays.asList(umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora()
                );


        // acao
        Locacao resultado = service.alugarFilme(usuario, filmes);

        // verificacao
        //4+4+3+2+1=14
        assertThat(resultado.getValor(), is(14.0));
    }

    @Test
    public void devePagar0PctNoFilme6()throws LocadoraException, FilmesSemEstoqueException {
        // cenario
        Usuario usuario = umUsuario().agora();
        List<Filme> filmes =
                Arrays.asList(umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora()
                );

        // acao
        Locacao resultado = service.alugarFilme(usuario, filmes);

        // verificacao
        //4+4+3+2+1+0=14
        assertThat(resultado.getValor(), is(14.0));
    }

    @Test
    public void deveDevolverNaSegundaAoAlugarNoSabado() throws LocadoraException, FilmesSemEstoqueException {
        Assume.assumeTrue(DataUtils.verificarDiaSemana(new Date(), Calendar.SATURDAY));

        Usuario usuario = umUsuario().agora();
        List<Filme> filmes =  Arrays.asList(umFilme().agora());

        Locacao retorno = service.alugarFilme(usuario, filmes);

        assertThat(retorno.getDataRetorno(), caiNumaSegunda());
    }

    @Test
    public void naoDeveAlugarFilmeParaNegativadoSPC() throws Exception {
        // cenario
        Usuario usuario = umUsuario().agora();
        Usuario usuario2 = umUsuario().comNome("Usuario 2").agora();
        List<Filme> filmes = Arrays.asList(umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora(),
                        umFilme().agora()
                );

        when(spc.possuiNegativacao(any(Usuario.class))).thenReturn(true);

        // acao
        try {
            service.alugarFilme(usuario2, filmes);
            Assert.fail();
        }  catch (LocadoraException e) {
            Assert.assertThat(e.getMessage(), is("Usuario negativado"));
        }

        //verificacao
        verify(spc).possuiNegativacao(usuario2);
    }

    @Test
    public void deveEnviarEmailParaLocacoesAtrasadas() {
        //cenario
        Usuario usuario = umUsuario().agora();
        Usuario usuario2 = umUsuario().comNome("Usuario em dia").agora();
        Usuario usuario3 = umUsuario().comNome("Outro atrasado").agora();
        List<Locacao> locacoes = Arrays.asList(
                umLocacao().atrasada().comUsuario(usuario).agora(),
                umLocacao().comUsuario(usuario2).agora(),
                umLocacao().atrasada().comUsuario(usuario3).agora(),
                umLocacao().atrasada().comUsuario(usuario3).agora()
        );

        when(dao.obterLocacoesPendentes()).thenReturn(locacoes);

        service.notificarAtrasos();

        verify(emailService, times(3)).notificarAtraso(any(Usuario.class));
        verify(emailService).notificarAtraso(usuario);
        verify(emailService, atLeast(2)).notificarAtraso(usuario3);
        verify(emailService, never()).notificarAtraso(usuario2);
        verifyNoMoreInteractions(emailService);

    }

    @Test
    public void deveTratarErroNoSPC() throws Exception {
        //cenario
        Usuario usuario = umUsuario().agora();
        List<Filme> filmes = Arrays.asList(umFilme().agora());

        when(spc.possuiNegativacao(usuario)).thenThrow(new Exception("Falha catastrófica"));

        exception.expect(LocadoraException.class);
        exception.expectMessage("Problemas com SPC, tente novamente");

        service.alugarFilme(usuario, filmes);


    }

    @Test
    public void deveProrrogarUmaLocacao() {
        //cenario
        Locacao locacao = umLocacao().agora();

        //acao
        service.prorrogarLocacao(locacao, 3);

        //verificacao
        ArgumentCaptor<Locacao> captor = ArgumentCaptor.forClass(Locacao.class);
        Mockito.verify(dao).salvar(captor.capture());

        Locacao locacaoRetornada = captor.getValue();
        error.checkThat(locacaoRetornada.getValor(), is(12.0));
        error.checkThat(locacaoRetornada.getDataLocacao(), ehHoje());
        error.checkThat(locacaoRetornada.getDataRetorno(), ehHojeComDiferencaDeDias(3));
    }
}