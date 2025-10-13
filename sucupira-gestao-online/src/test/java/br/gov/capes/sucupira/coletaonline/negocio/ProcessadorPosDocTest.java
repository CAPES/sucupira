package br.gov.capes.sucupira.coletaonline.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.coletaonline.negocio.PosDocValidador.MensagemValidacaoPosDoc;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;

/**
 * Classe de testes unitários responsáveis por validar as regras de negócio do caso de uso Manter Pós-Doc (RIN_088)
 */
public class ProcessadorPosDocTest extends AbstractSucupiraTeste {

    @InjectMocks
    private PosDocValidador posDocValidador;

    @Mock
    private PosDocDao posDocDao;

    @Mock
    private AutorProducaoDao autorProducaoDao;

    @Mock
    private BancaExaminadoraDao bancaExaminadoraDao;

    @Mock
    private MembroProjetoDao membroProjetoDao;

    @Mock
    private DocenteTurmaDao docenteTurmaDao;

    @Mock
    private OrientacaoDao orientacaoDao;

    @Mock
    private DiscenteDao discenteDao;

    @Mock
    private DocenteDao docenteDao;

    @Mock
    private ParticipanteExternoDao participanteExternoDao;
    
    @Mock
    AutorProducaoDao daoAutorProducao;

    @Override
    public void inicializaProcessador() {

    }

    @Override
    public void inicializaDao() {
        PosDoc posDoc = getPosDoc();
        posDoc.setVinculoAtual(new PosDocVinculo());
        posDoc.getVinculoAtual().setDataFim(new Date());

        when(posDocDao.findPosDoc(null, null, posDoc.getPessoa().getId(), null, posDoc.getPrograma().getId(), null, null)).thenReturn(null);

        when(autorProducaoDao.existeAutorAlgumaProducao(posDoc.getPessoa().getId(), posDoc.getPrograma().getId(), posDoc.getVinculoAtual().getDataFim())).thenReturn(false);

        when(bancaExaminadoraDao.findQtdParticipacaoByCategoriaProgramaDataVerificacao(0, 0, 0, posDoc.getId(), posDoc.getVinculoAtual().getDataFim())).thenReturn(0L);

        when(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0, posDoc.getVinculoAtual().getDataFim())).thenReturn(0L);

        when(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), CalendarUtil.getAno(posDoc.getVinculoAtual().getDataFim()))).thenReturn(0L);

        when(orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, 0, posDoc.getId(), posDoc.getPrograma().getId(), posDoc.getVinculoAtual().getDataFim())).thenReturn(0L);

        when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(posDoc.getPessoa().getId(), posDoc.getPrograma().getId(), 0, null)).thenReturn(null);

        when(docenteDao.findDatasNoPrograma(0, posDoc.getPessoa().getId(), posDoc.getPrograma().getId())).thenReturn(new ArrayList<Pair<Date, Date>>());

        when(participanteExternoDao.findDatasNoPrograma(0, getPosDoc().getPessoa().getId(), posDoc.getPrograma().getId())).thenReturn(new ArrayList<Pair<Date, Date>>());
    }

    @Test
    public final void cadastrar_posDocNulo_excecao() throws NegocioException, DAOException {
        exception.expect(NegocioExceptionMatcher.hasCode("Dados do Pós-Doc não informados."));

        posDocValidador.validaCadastro(null);
    }

    @Test
    public final void cadastrar_posDocDadosObrigatoriosNaoPreenchidos_excecao() throws NegocioException, DAOException {
        exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do Pós-Doc não foram informados."));

        posDocValidador.validaCadastro(new PosDoc());
    }

    /**
     * E4 - Pós-Doc já vinculado ao programa
     * @throws DAOException 
     */
    @Test
    public final void cadastrar_posDocVinculadoAoPrograma_excecao() throws NegocioException, DAOException {
        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG787.mensagem));

        PosDoc posDoc = getPosDoc();
        when(posDocDao.findPosDoc(null, null, posDoc.getPessoa().getId(), null, posDoc.getPrograma().getId(), null, null)).thenReturn(CloneUtil.clone(posDoc));

        posDoc.setId(0);

        posDocValidador.validaCadastro(posDoc);
    }

    @Test
    public final void cadastrar_posDocVinculadoDiscenteAoPrograma_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como discente no programa."));

        PosDoc posDoc = getPosDoc();

        Discente discenteVinculadoPrograma = new Discente();
        discenteVinculadoPrograma.setId(1);
        discenteVinculadoPrograma.setSituacaoAtual(new DiscenteSituacaoCurso());
        discenteVinculadoPrograma.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao());
        discenteVinculadoPrograma.getSituacaoAtual().getDiscenteSituacao().setId(1);
        discenteVinculadoPrograma.getSituacaoAtual().getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);

        when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(posDoc.getPessoa().getId(), posDoc.getPrograma().getId(), 0, null)).thenReturn(discenteVinculadoPrograma);

        posDocValidador.validaVinculacaoPosDocOutrasCategorias(posDoc);
    }

    @Test
    public final void cadastrar_posDocVinculadoDocenteAoPrograma_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como docente no programa no período informado."));

        PosDoc posDoc = getPosDoc();

        List<Pair<Date, Date>> parDatasVinculoDocente = new ArrayList<>();
        parDatasVinculoDocente.add(new Pair<Date, Date>(CalendarUtil.criarData(1, 1, 2017), null));
        
        PosDocVinculo vinculo = new PosDocVinculo();
        vinculo.setDataInicio(new Date());
        posDoc.getVinculos().add(vinculo);

        when(docenteDao.findDatasNoPrograma(0, posDoc.getPessoa().getId(), posDoc.getPrograma().getId())).thenReturn(parDatasVinculoDocente);

        posDocValidador.validaVinculacaoPosDocOutrasCategorias(posDoc);
    }

    @Test
    public final void cadastrar_posDocVinculadoParticipanteExternoAoPrograma_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa no período informado."));

        PosDoc posDoc = getPosDoc();

        List<Pair<Date, Date>> parDatasVinculoParticipante = new ArrayList<>();
        parDatasVinculoParticipante.add(new Pair<Date, Date>(CalendarUtil.criarData(1, 1, 2017), null));
        
        PosDocVinculo vinculo = new PosDocVinculo();
        vinculo.setDataInicio(new Date());
        posDoc.getVinculos().add(vinculo);

        when(participanteExternoDao.findDatasNoPrograma(0, getPosDoc().getPessoa().getId(), posDoc.getPrograma().getId())).thenReturn(parDatasVinculoParticipante);

        posDocValidador.validaVinculacaoPosDocOutrasCategorias(posDoc);
    }

    /**
     * E10 - Data de vinculação anterior à data de associação da IES com o programa
     * @throws DAOException 
     */
    @Test
    public final void cadastrar_posDocDataVinculacaoAnteriorDataAssociacaoIESPrograma_excecao() throws NegocioException, DAOException {
        PosDoc posDoc = getPosDoc();

        Calendar dataInicioPeriodo = Calendar.getInstance();
        dataInicioPeriodo.add(Calendar.DATE, -1);
        posDoc.getVinculoAtual().setDataFim(dataInicioPeriodo.getTime());
        posDoc.getVinculoAtual().setDataInicio(dataInicioPeriodo.getTime());
        
        posDoc.getVinculos().add(posDoc.getVinculoAtual());

        exception.expect(
                NegocioExceptionMatcher.hasCode(String.format(PosDocValidador.MensagemValidacaoPosDoc.MSG794.mensagem, 
                StringUtil.formataData(posDoc.getProgramaInstituicaoEnsino().getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy"))));
        posDocValidador.validaCadastro(posDoc);
    }

    /**
     * E15 - Data de fim de vínculo menor que data de início de vínculo
     * @throws DAOException 
     */
    @Test
    public final void cadastrar_posDocDataFimVinculoMenorDataInicioVinculo_excecao() throws NegocioException, DAOException {
        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG267.mensagem));

        PosDoc posDoc = getPosDoc();

        Calendar dataFimOntem = Calendar.getInstance();
        dataFimOntem.add(Calendar.DATE, -1);
        posDoc.getVinculoAtual().setDataFim(dataFimOntem.getTime());
        posDoc.getVinculos().add(posDoc.getVinculoAtual());

        posDocValidador.validaCadastro(posDoc);
    }

    /**
     * E16 - Cadastrar pós-doc com idade inferior a dezoito anos
     * @throws DAOException 
     */
    @Ignore
    @Test
    public final void cadastrar_posDocIdadeInferiorDezoitoAnos_excecao() throws NegocioException, DAOException {
        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG533.mensagem));

        PosDoc posDoc = getPosDoc();

        posDoc.getPessoaFisica().setDtNascimento(new Date());

        posDocValidador.validaCadastro(posDoc);
    }

    /**
     * E19 - Data de fim de vínculo maior do que a data atual
     * @throws DAOException 
     */
    @Test
    public final void cadastrar_posDocDataFimVinculoMaiorDataAtual_excecao() throws NegocioException, DAOException {
        exception.expect(NegocioExceptionMatcher.hasCode(String.format(PosDocValidador.MensagemValidacaoPosDoc.MSG536.mensagem, "Data Fim")));
        PosDoc posDoc = getPosDoc();

        Calendar dataFimAmanha = Calendar.getInstance();
        dataFimAmanha.add(Calendar.DATE, +1);
        posDoc.getVinculoAtual().setDataFim(dataFimAmanha.getTime());
        posDoc.getVinculos().add(posDoc.getVinculoAtual());
 
        posDocValidador.validaCadastro(posDoc);
    }

    /**
     * E20 - Data de início de vínculo maior que a data atual
     * @throws DAOException 
     */
    @Test
    public final void cadastrar_posDocDataInicioVinculoMaiorDataAtual_excecao() throws NegocioException, DAOException {
        exception.expect(NegocioExceptionMatcher.hasCode(String.format(PosDocValidador.MensagemValidacaoPosDoc.MSG536.mensagem, "Data Ínicio")));

        PosDoc posDoc = getPosDoc();

        Calendar dataInicioAmanha = Calendar.getInstance();
        dataInicioAmanha.add(Calendar.DATE, +1);
        posDoc.getVinculoAtual().setDataInicio(dataInicioAmanha.getTime());
        posDoc.getVinculos().add(posDoc.getVinculoAtual());

        posDocValidador.validaCadastro(posDoc);
    }

//    /**
//     * E30 - Informar início de bolsa maior que data atual
//     */
//    @Test
//    public final void cadastrar_bolsaPosDocDataInicioBolsaMaiorDataAtual_excecao() {
//        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG799.mensagem));
//    }

    /**
     * E8 - Remover pós-doc com referência de projeto de pesquisa
     */
    @Test
    public final void remover_posDocPossuiReferenciaProjetoPesquisa_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG788.mensagem));

        PosDoc posDoc = getPosDoc();

        when(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0)).thenReturn(1L);

        posDocValidador.validaRemocao(posDoc);
    }

    /**
     * E11 - Remover pós-doc com referência de turma
     */
    @Test
    public final void remover_posDocPossuiReferenciaTurma_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG789.mensagem));

        PosDoc posDoc = getPosDoc();

        when(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0)).thenReturn(1L);
        when(daoAutorProducao.findByRelacionamentoPrograma(posDoc.getRelacionamentoPessoa().getId(), posDoc.getPrograma().getId())).thenReturn(new ArrayList<AutorProducao>());

        posDocValidador.validaRemocao(posDoc);
    }

    /**
     * E13 - Remover pós-doc com referência de produção intelectual
     */
    @Test
    public final void remover_posDocPossuiReferenciaProducaoIntelectual_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG790.mensagem));

        PosDoc posDoc = getPosDoc();

        List<AutorProducao> producoes = new ArrayList<AutorProducao>();
        producoes.add(new AutorProducao());
        
        when(autorProducaoDao.existeAutorAlgumaProducao(posDoc.getPessoa().getId(), posDoc.getPrograma().getId())).thenReturn(true);
        when(daoAutorProducao.findByRelacionamentoPrograma(posDoc.getRelacionamentoPessoa().getId(), posDoc.getPrograma().getId())).thenReturn(producoes);

        posDocValidador.validaRemocao(posDoc);
    }

    /**
     * E14 - Remover pós-doc com referência de trabalho de conclusão
     */
    @Test
    public final void remover_posDocPossuiReferenciaTrabalhoConclusao_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG791.mensagem));

        PosDoc posDoc = getPosDoc();

        when(bancaExaminadoraDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0)).thenReturn(1L);

        posDocValidador.validaRemocao(posDoc);
    }

    @Test
    public final void desvicular_posDocNulo_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode("Dados do Pós-Doc não informados."));

        posDocValidador.validaDesvinculacao(null);
    }

    @Test
    public final void desvicular_posDocDadosObrigatoriosNaoPreenchidos_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios para a desvinculação do Pós-Doc não foram informados."));

        posDocValidador.validaDesvinculacao(getPosDoc());
    }

    /**
     * E24 - Desvincular pós-doc com referência com produção intelectual
     */
    @Test
    public final void desvincular_posDocPossuiReferenciaProducaoIntelectual_excecao() throws NegocioException {
    	lancaNegocioException((MensagemValidacaoPosDoc.MSG795.mensagem));

        PosDoc posDoc = getPosDoc();
        posDoc.getVinculoAtual().setDataFim(new Date());

        when(autorProducaoDao.existeAutorAlgumaProducao(posDoc.getRelacionamentoPessoa().getId(), posDoc.getRelacionamentoPessoa().getTipoRelacionamento().getId(), posDoc.getPrograma().getId(), posDoc.getVinculoAtual().getDataFim())).thenReturn(true);

        posDocValidador.validaDesvinculacao(posDoc);
    }

    /**
     * E25 - Desvincular pós-doc com referência com trabalho de conclusão
     */
    @Test
    public final void desvincular_posDocPossuiReferenciaTrabalhoConclusao_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG796.mensagem));

        PosDoc posDoc = getPosDoc();
        posDoc.getVinculoAtual().setDataFim(new Date());

        when(bancaExaminadoraDao.findQtdParticipacaoByCategoriaProgramaDataVerificacao(0, 0, 0, posDoc.getId(), posDoc.getVinculoAtual().getDataFim())).thenReturn(1L);

        posDocValidador.validaDesvinculacao(posDoc);
    }

    /**
     * E26 - Desvincular pós-doc com referência com projeto de pesquisa
     */
// 	Regra removida do processador a pedido da DAV
//    @Test
//    public final void desvincular_posDocPossuiReferenciaProjetoPesquisa_excecao() throws NegocioException {
//        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG797.mensagem));
//
//        PosDoc posDoc = getPosDoc();
//        posDoc.getVinculoAtual().setDataFim(new Date());
//
//        when(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0, posDoc.getVinculoAtual().getDataFim())).thenReturn(1L);
//
//        posDocValidador.validaDesvinculacao(posDoc);
//    }

    /**
     * E28 - Desvincular pós-doc com referência em coorientação
     */
// 	Regra removida do processador a pedido da DAV
//    @Test
//    public final void desvincular_posDocPossuiReferenciaCoorientacao_excecao() throws NegocioException {
//        exception.expect(NegocioExceptionMatcher.hasCode(PosDocValidador.MensagemValidacaoPosDoc.MSG799.mensagem));
//
//        PosDoc posDoc = getPosDoc();
//        posDoc.getVinculoAtual().setDataFim(new Date());
//
//        when(orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, 0, posDoc.getId(), posDoc.getPrograma().getId(), posDoc.getVinculoAtual().getDataFim())).thenReturn(1L);
//
//        posDocValidador.validaDesvinculacao(posDoc);
//    }

    @Test
    public final void vincular_posDocNulo_excecao() throws NegocioException {
        exception.expect(NegocioExceptionMatcher.hasCode("Dados do Pós-Doc não informados."));

        posDocValidador.validaVinculacao(null);
    }

    @Test
    public final void cadastrar_posDoc() throws NegocioException, DAOException {
        posDocValidador.validaCadastro(getPosDoc());

        Assert.assertTrue(true);
    }

    @Test
    public final void alterar_posDoc() throws NegocioException, DAOException {
        posDocValidador.validaCadastro(getPosDoc());

        Assert.assertTrue(true);
    }

    @Test
    public final void remover_posDoc() throws NegocioException {
        posDocValidador.validaRemocao(getPosDoc());

        Assert.assertTrue(true);
    }

    @Test
    public final void desvincular_posDoc() throws NegocioException {
        PosDoc posDoc = getPosDoc();
        posDoc.getVinculoAtual().setDataFim(new Date());

        posDocValidador.validaDesvinculacao(posDoc);

        Assert.assertTrue(true);
    }
    
    @Test
    public final void adicionarVinculo_periodoConcomitanteOutroVinculo_excecao(){
    	
    }

    private PosDoc getPosDoc() {
        PosDoc posDoc = new PosDoc();
        posDoc.setId(1);
        posDoc.setVinculoAtual(new PosDocVinculo());
        posDoc.getVinculoAtual().setDataInicio(new Date());
        posDoc.setVinculos(new ArrayList<PosDocVinculo> ());

        posDoc.getProgramaInstituicaoEnsino().setId(1);

        Programa programa = new Programa(1);
        programa.setNome("PPG Teste");
        posDoc.setPrograma(programa);
        posDoc.getProgramaInstituicaoEnsino().setPrograma(programa);

        ProgramaIesPeriodo periodoProgIes = new ProgramaIesPeriodo();
        periodoProgIes.setId(1);
        periodoProgIes.setDataInclusao(new Date());
        posDoc.getProgramaInstituicaoEnsino().setPeriodoAtual(periodoProgIes);

        posDoc.setRelacionamentoPessoa(new RelacionamentoPessoa(1));
        posDoc.getRelacionamentoPessoa().setSuperPapel(new PapelPessoa(1));
        posDoc.getRelacionamentoPessoa().setSubPapel(new PapelPessoa(1));
        posDoc.getRelacionamentoPessoa().getSubPapel().setTipoPapel(new TipoPapelPessoa(1));
        posDoc.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa(1));

        posDoc.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(1));
        posDoc.getPessoa().setNmPessoa("Teste");
        posDoc.getPessoa().setTipoIdentificador(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
        posDoc.getPessoa().setDsIdentificadorRegistrado("95026630049");

        posDoc.getPessoa().setCorreioEletronico(new CorreioEletronico("teste@capes.gov.br"));
        posDoc.getPessoa().getCorreioEletronico().setId(1);

        posDoc.getPessoaFisica().setDtNascimento(CalendarUtil.criarData(1, 1, 1953));

        return posDoc;
    }

}