package br.gov.capes.sucupira.avaliacao.negocio;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoDocumentoDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecurso;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.mensagem.MensagemNegocioRecurso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Caso de teste do caso de uso Manter Recurso (SUC_REC_UC001)
 * 
 * @author taekob
 *
 */
public class ProcessadorRecursoTest extends AbstractSucupiraTeste {
	
	@InjectMocks
	private ProcessadorRecurso processador;
	
	@Mock
	private FichaAvaliacaoProgramaDao fichaAvaliacaoProgramaDao;
	
	@Mock
	private AvaliacaoProgramaDao avaliacaoProgramaDao;
	
	@Mock
	private SituacaoAvaliacaoProgramaDao situacaoAvaliacaoProgramaDao;
	
	@Mock
	private PropostaSituacaoDao propostaSituacaoDao;
	
	@Mock
	private ReconsideracaoDao reconsideracaoDao;
	
	@Mock
	private RecursoDao recursoDao;
	
	@Mock
	private RecursoAvaliacaoPropostaDao recursoAvaliacaoPropostaDao;
	
	@Mock
	private RecursoAvaliacaoProgramaDao recursoAvaliacaoProgramaDao;
	
	@Mock
	private RecursoDocumentoDao recursoDocumentoDao;
	
	@Mock
	private GenericDao genericDao;
	
	@Override
	public void inicializaProcessador() {
		// TODO Auto-generated method stub
		
	}
	
	@Override
	public void inicializaDao() {
		
		// Carregamento padrão dos daos utilizados nos recursos de avaliação de programa
		final RecursoAvaliacaoPrograma recursoPrograma = getRecursoAvaliacaoPrograma();
		
		when(fichaAvaliacaoProgramaDao.findById(recursoPrograma.getFichaPrograma().getId())).thenReturn(getFichaPrograma());
		
		when(reconsideracaoDao.findByPreenchimentoFicha(recursoPrograma.getPreenchimentoFicha().getId()))
			.thenReturn(getReconsideracao());
		
		when(avaliacaoProgramaDao.findByProgramaPeriodo(recursoPrograma.getFichaPrograma().getPrograma().getId(), 
				recursoPrograma.getPeriodoAvaliacao().getId()))
			.thenReturn(getAvaliacaoPrograma());
		
		when(situacaoAvaliacaoProgramaDao.findAtualByAvaliacaoPrograma(getAvaliacaoPrograma().getId()))
			.thenReturn(getSituacaoAvaliacaoProgramaComResultadoPublicadoReconsideracao());
		
		when(recursoAvaliacaoProgramaDao.findByPeriodoPrograma(recursoPrograma.getPeriodoAvaliacao().getId(), 
				recursoPrograma.getFichaPrograma().getPrograma().getId()))
			.thenReturn(new RecursoAvaliacaoPrograma());
		
		when(recursoDocumentoDao.findByRecurso(recursoPrograma.getId())).thenReturn(getListaRecursoDocumento());
		
		// Carregamento padrão dos daos utilizados nos recursos de avaliação de proposta de cursos novos
		RecursoAvaliacaoProposta recursoProposta = getRecursoAvaliacaoProposta();
		
		when(propostaSituacaoDao.findSituacaoAtualPropostaPrograma(recursoProposta.getFichaProposta().getProposta().getId()))
			.thenReturn(getPropostaSituacaoComResultadoPublicadoReconsideracao());
		
		when(recursoAvaliacaoPropostaDao.findByPeriodoProposta(recursoProposta.getPeriodoAvaliacao().getId(), 
				recursoProposta.getFichaProposta().getProposta().getId()))
			.thenReturn(new RecursoAvaliacaoProposta());
		
		// Carregamento padrão dos daos utilizados nos recursos
		recursoPrograma.setStatusRecurso(StatusRecurso.CONSISTENTE);
		List<Recurso> recursos = new ArrayList<>();
		recursos.add(recursoPrograma);
		when(recursoDao.findById(new ArrayList<Long>(){{add(recursoPrograma.getId());}}))
			.thenReturn(recursos);
		
	}
	
	@Test
	public final void cadastra_RecursoNulo_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados do recurso não informados."));
		
		processador.cadastra(null);
	}

	@Test
	public final void cadastra_RecursoAvaliacaoProgramaNaoPreenchido_excecao() throws NegocioException, DAOException  {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do recurso não foram informados."));
		
		processador.cadastra(new RecursoAvaliacaoPrograma());
	}
	
	@Test
	public final void cadastra_RecursoAvaliacaoCursosNovosNaoPreenchido_excecao() throws NegocioException, DAOException  {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do recurso não foram informados."));
		
		processador.cadastra(new RecursoAvaliacaoProposta());
	}
	
	/**
	 * Caso de teste que verifica a exceção E- (Solicitar recurso sem informar proposta de curso novo).
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoAvaliacaoCursosNovosSemInformarProposta_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG021.getMsg()));
		
		RecursoAvaliacaoProposta recurso = getRecursoAvaliacaoProposta();
		recurso.setFichaProposta(null);
		
		processador.cadastra(recurso);
	}
	
	/**
	 * Caso de teste que verifica a exceção E5 (Solicitar recurso sem informar programa).
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoAvaliacaoProgramaSemInformarPrograma_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG007.getMsg()));
		
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		recurso.setFichaPrograma(null);
		
		processador.cadastra(recurso);
	}
	
	/**
	 * Caso de teste que verifica a exceção E6 (Solicitar recurso para programa sem reconsideração ou resultado não publicado).
	 * @throws DAOException 
	 */
//	@Test
//	public final void cadastra_RecursoAvaliacaoProgramaSemReconsideracao_excecao() throws NegocioException, DAOException  {
//		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG006.getMsg()));
//		
//		when(reconsideracaoDao.findByPreenchimentoFicha(getRecursoAvaliacaoPrograma().getPreenchimentoFicha().getId()))
//			.thenReturn(null);
//		
//		processador.cadastra(getRecursoAvaliacaoPrograma());
//	}
	
//	@Test
//	public final void cadastra_RecursoAvaliacaoCursosNovosSemReconsideracao_excecao() throws NegocioException, DAOException  {
//		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG020.getMsg()));
//		
//		when(reconsideracaoDao.findByPreenchimentoFicha(getRecursoAvaliacaoProposta().getPreenchimentoFicha().getId()))
//			.thenReturn(null);
//		
//		processador.cadastra(getRecursoAvaliacaoProposta());
//	}
	
	/**
	 * Caso de teste que verifica a exceção E6 (Solicitar recurso para programa sem reconsideração ou resultado não publicado).
	 * @throws DAOException 
	 */
//	@Test
//	public final void cadastra_RecursoAvaliacaoProgramaReconsideracaoNaoConcluida_excecao() throws NegocioException, DAOException  {
//		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG006.getMsg()));
//		
//		when(situacaoAvaliacaoProgramaDao.findAtualByAvaliacaoPrograma(getAvaliacaoPrograma().getId()))
//			.thenReturn(getSituacaoAvaliacaoProgramaDiferenteResultadoPublicadoReconsideracao());
//		
//		processador.cadastra(getRecursoAvaliacaoPrograma());
//	}
	
	@Test
	public final void cadastra_RecursoAvaliacaoCursosNovosReconsideracaoNaoConcluida_excecao() throws NegocioException, DAOException  {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG020.getMsg()));
		
		when(propostaSituacaoDao.findSituacaoAtualPropostaPrograma(getRecursoAvaliacaoProposta().getFichaProposta().getProposta().getId()))
			.thenReturn(getPropostaSituacaoDiferenteResultadoPublicadoReconsideracao());
		
		processador.cadastra(getRecursoAvaliacaoProposta());
	}
	
	/**
	 * Caso de teste que verifica a exceção E7 (Recurso em duplicidade para APCN).
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoAvaliacaoCursosNovosJaExistente_excecao() throws NegocioException, DAOException  {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG012.getMsg()));
		
		RecursoAvaliacaoProposta recurso = getRecursoAvaliacaoProposta();
		RecursoAvaliacaoProposta recursoRetorno = getRecursoAvaliacaoProposta();
		recursoRetorno.setId(2);
		
		when(recursoAvaliacaoPropostaDao.findByPeriodoProposta(recurso.getPeriodoAvaliacao().getId(), 
				recurso.getFichaProposta().getProposta().getId()))
			.thenReturn(recursoRetorno);
		
		processador.cadastra(getRecursoAvaliacaoProposta());
	}
	
	/**
	 * Caso de teste que verifica a exceção E9 (Tamanho do anexo superior ao máximo permitido).
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoAnexoTamanhoSuperior_excecao() throws NegocioException, DAOException  {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG011.getMsg()));
		
		Recurso r = getRecursoAvaliacaoProposta();
		r.getDocumentos().add(getRecursoDocumento("exemplo.doc", RecursoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE + ArquivoUtil.mbyteToByte(1), false));
		
		processador.cadastra(r);
	}
	
	/**
	 * Caso de teste que verifica a exceção E10 (Solicitar anexação de arquivo com extensão inválida).
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoAnexoExtensaoInvalida_excecao() throws NegocioException, DAOException  {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG010.getMsg()));

		
		Recurso r = getRecursoAvaliacaoProposta();
		r.getDocumentos().add(getRecursoDocumento("exemplo.txt", ArquivoUtil.mbyteToByte(1), false));
		
		processador.cadastra(r);
	}
	
	/**
	 * Caso de teste que verifica a exceção E11 (Recurso em duplicidade para avaliação de programa).
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoAvaliacaoProgramaJaExistente_excecao() throws NegocioException, DAOException  {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG008.getMsg()));
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		
		RecursoAvaliacaoPrograma recursoRetorno = getRecursoAvaliacaoPrograma();
		recursoRetorno.setId(2);
		
		when(recursoAvaliacaoProgramaDao.findByPeriodoPrograma(recurso.getPeriodoAvaliacao().getId(), 
				recurso.getFichaPrograma().getPrograma().getId()))
			.thenReturn(recursoRetorno);
		
		processador.cadastra(recurso);
	}
	
	/**
	 * Caso de teste que verifica a exceção E12 (Informar a mesma nota para recurso que alterou nota do programa).
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoNotaAtribuidaIgualNotaAvaliacaoPrograma_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG013.getMsg()));
		
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		recurso.setAlteraNota(true);
		recurso.setNotaRecurso(4);
		
		Reconsideracao rec = getReconsideracao();
		rec.setNotaMestradoCtc(4);
		
		when(reconsideracaoDao.findByPreenchimentoFicha(rec.getId())).thenReturn(rec);
		
		processador.concluiCadastro(recurso);
	}
	
	/**
	 * Caso de teste que verifica a exceção E12 (Informar a mesma nota para recurso que alterou nota do programa).
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoNotaEDescredenciamentoAtribuidosIgualNotaEDescredenciamentoAvaliacaoPrograma_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG013.getMsg()));
		
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		recurso.setAlteraNota(true);
		recurso.setNotaRecurso(3);
		recurso.setDescredenciaDoutorado(false);
		
		processador.concluiCadastro(recurso);
	}
	
	/**
	 * Caso de teste que verifica a exceção E13 (Concluir inclusão/alteração de recurso sem anexar documento).
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoSemAnexarDocumentos_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG017.getMsg()));
		
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		
		when(recursoDocumentoDao.findByRecurso(recurso.getId())).thenReturn(new ArrayList<RecursoDocumento>());
		
		processador.concluiCadastro(recurso);
	}
	
	@Test
	public final void cadastra_RecursoSemDocumentoExibidoPortalPublico_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG017.getMsg()));
		
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		when(recursoDocumentoDao.findByRecurso(recurso.getId())).thenReturn(new ArrayList<RecursoDocumento>() {{ add(getRecursoDocumento("exemplo2.doc", ArquivoUtil.mbyteToByte(2), false)); }});
		
		processador.concluiCadastro(recurso);
	}
	
	/**
	 * Caso de teste que verifica a exceção E14 (Concluir inclusão/alteração de recurso sem preencher campos da aba parecer).
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	@Test
	public final void cadastra_RecursoAbaParecerNaoPreenchida_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG018.getMsg()));
		
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		recurso.setParecerComissaoRecurso(null);
		
		processador.concluiCadastro(recurso);
	}
	
	@Test
	public final void cadastra_RecursoNotaAtribuidaIgualNotaAvaliacaoCursosNovos_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG022.getMsg()));
		
		RecursoAvaliacaoProposta recurso = getRecursoAvaliacaoProposta();
		recurso.setAlteraNotaMestrado(true);
		recurso.setNotaMestradoRecurso(3);
		
		processador.concluiCadastro(recurso);
	}
	
	@Test
	public final void cadastra_RecursoSemDocumentos_StatusInconsistente() throws NegocioException, DAOException{
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		processador.cadastra(recurso);
		
		assertEquals(StatusRecurso.INCONSISTENTE, recurso.getStatusRecurso());
	}
	
	@Test
	public final void cadastra_RecursoSemParecer_StatusInconsistente() throws NegocioException, DAOException{
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		recurso.setParecerComissaoRecurso("");
		processador.cadastra(recurso);
		
		assertEquals(StatusRecurso.INCONSISTENTE, recurso.getStatusRecurso());
	}
	
	@Test
	public final void concluiCadastro_Recurso_StatusConsistente() throws NegocioException, DAOException{
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		processador.concluiCadastro(recurso);
		
		assertEquals(StatusRecurso.CONSISTENTE, recurso.getStatusRecurso());
	}
	
	@Test
	public final void cadastra_Recurso_StatusPublicado_excecao() throws NegocioException, DAOException{
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		
		RecursoAvaliacaoPrograma recursoRetorno = getRecursoAvaliacaoPrograma();
		recursoRetorno.setStatusRecurso(StatusRecurso.PUBLICADO);
		
		when(recursoAvaliacaoProgramaDao.findByPeriodoPrograma(recurso.getPeriodoAvaliacao().getId(), 
				recurso.getFichaPrograma().getPrograma().getId()))
			.thenReturn(recursoRetorno);
		
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG023.getMsg()));
		
		processador.cadastra(recurso);
	}
	
	@Test
	public final void concluiCadastro_Recurso_StatusPublicado_excecao() throws NegocioException, DAOException{
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		
		RecursoAvaliacaoPrograma recursoRetorno = getRecursoAvaliacaoPrograma();
		recursoRetorno.setStatusRecurso(StatusRecurso.PUBLICADO);
		
		when(recursoAvaliacaoProgramaDao.findByPeriodoPrograma(recurso.getPeriodoAvaliacao().getId(), 
				recurso.getFichaPrograma().getPrograma().getId()))
			.thenReturn(recursoRetorno);
		
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG023.getMsg()));
		
		processador.concluiCadastro(recurso);
	}
	
	@Test
	public final void remover_Recurso_StatusPublicado_excecao() throws NegocioException{
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		
		RecursoAvaliacaoPrograma recursoRetorno = getRecursoAvaliacaoPrograma();
		recursoRetorno.setStatusRecurso(StatusRecurso.PUBLICADO);
		
		when(recursoAvaliacaoProgramaDao.findById(recurso.getId())).thenReturn(recursoRetorno);
		
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG024.getMsg()));
		
		processador.remove(recurso);
	}
	
	@Test
	public final void publicar_Recurso_StatusPublicado_excecao() throws NegocioException{
		final RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		recurso.setStatusRecurso(StatusRecurso.PUBLICADO);
		recurso.setDataPublicacao(new Date());
		
		exception.expect(NegocioExceptionMatcher.hasCode(String.format(MensagemNegocioRecurso.MSG029.getMsg(),
				recurso.getNumeroAno(), CalendarUtil.formatDate(recurso.getDataPublicacao()))));
		
		List<Recurso> recursos = new ArrayList<>();
		recursos.add(recurso);
		
		when(recursoDao.findById(new ArrayList<Long>(){{add(recurso.getId());}}))
			.thenReturn(recursos);
		
		processador.publicar(recursos, new Date());
	}
	
	@Test
	public final void publicar_Recurso_StatusInconsistente_excecao() throws NegocioException{
		final RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		recurso.setStatusRecurso(StatusRecurso.INCONSISTENTE);
		
		exception.expect(NegocioExceptionMatcher.hasCode(String.format(MensagemNegocioRecurso.MSG028.getMsg(),recurso.getNumeroAno())));
		
		List<Recurso> recursos = new ArrayList<>();
		recursos.add(recurso);
		
		when(recursoDao.findById(new ArrayList<Long>(){{add(recurso.getId());}}))
			.thenReturn(recursos);
		
		processador.publicar(recursos, new Date());
	}
	
	@Test
	public final void publicar_SemRecurso_excecao() throws NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG026.getMsg()));
		
		processador.publicar(null, new Date());
	}
	
	@Test
	public final void publicar_SemDataPublicacao_excecao() throws NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioRecurso.MSG027.getMsg()));
		
		RecursoAvaliacaoPrograma recurso = getRecursoAvaliacaoPrograma();
		recurso.setStatusRecurso(StatusRecurso.CONSISTENTE);
		List<Recurso> recursos = new ArrayList<>();
		recursos.add(recurso);
		
		processador.publicar(recursos, null);
	}
	
	private void preencheDadosRecurso(Recurso recurso){
		recurso.setId(1);
		recurso.setNumero(1);
		recurso.setAno(2017);
		recurso.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		recurso.setPeriodoAvaliacao(new PeriodoAvaliacao());
		recurso.getPeriodoAvaliacao().setId(1);
		recurso.setDataRecurso(new Date());
		recurso.setNumeroProcessoSei("1/2017.00");
		recurso.setParecerComissaoRecurso("parecer comissão recurso");
		recurso.setParecerFinalMerito("parecer final merito");
		recurso.setDocumentos(getListaRecursoDocumento());
	}
	
	private RecursoAvaliacaoPrograma getRecursoAvaliacaoPrograma(){
		RecursoAvaliacaoPrograma recurso = new RecursoAvaliacaoPrograma();
		preencheDadosRecurso(recurso);
		recurso.setFichaPrograma(new FichaAvaliacaoPrograma());
		recurso.getFichaPrograma().setId(1);
		recurso.getFichaPrograma().setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
		recurso.getFichaPrograma().getPreenchimentoFicha().setId(1);
		recurso.getFichaPrograma().setPrograma(new Programa(1));
		
		return recurso;
	}
	
	private RecursoAvaliacaoProposta getRecursoAvaliacaoProposta(){
		RecursoAvaliacaoProposta recurso = new RecursoAvaliacaoProposta();
		preencheDadosRecurso(recurso);
		recurso.setFichaProposta(new FichaAvaliacaoProposta());
		recurso.getFichaProposta().setId(1);
		recurso.getFichaProposta().setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
		recurso.getFichaProposta().getPreenchimentoFicha().setId(1);
		recurso.getFichaProposta().setProposta(new PropostaPrograma(1));
		
		return recurso;
	}
	
	private Reconsideracao getReconsideracao(){
		Reconsideracao r = new Reconsideracao();
		r.setId(1);
		r.setNotaMestradoCtc(3);
		return r;
	}
	
	private AvaliacaoPrograma getAvaliacaoPrograma(){
		return new AvaliacaoPrograma(1L);
	}
	
	private SituacaoAvaliacaoPrograma getSituacaoAvaliacaoProgramaComResultadoPublicadoReconsideracao(){
		SituacaoAvaliacaoPrograma s = new SituacaoAvaliacaoPrograma();
		s.setId(1);
		s.setTipo(new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_RECONSIDERACAO));
		
		return s;
	}
	
	private SituacaoAvaliacaoPrograma getSituacaoAvaliacaoProgramaDiferenteResultadoPublicadoReconsideracao(){
		SituacaoAvaliacaoPrograma s = new SituacaoAvaliacaoPrograma();
		s.setId(1);
		s.setTipo(new TipoSituacaoAvaliacaoPrograma(0));
		
		return s;
	}
	
	private PropostaSituacao getPropostaSituacaoComResultadoPublicadoReconsideracao(){
		PropostaSituacao s = new PropostaSituacao(1);
		s.setTipo(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO));
		
		return s;
	}
	
	private PropostaSituacao getPropostaSituacaoDiferenteResultadoPublicadoReconsideracao(){
		PropostaSituacao s = new PropostaSituacao(1);
		s.setTipo(new TipoSituacaoProposta(0));
		
		return s;
	}
	
	private RecursoDocumento getRecursoDocumento(String nome, long tamanho, boolean exibirPortalPublico) {
		RecursoDocumento rd = new RecursoDocumento();
		
		rd.setId(1);
		rd.setTipoRecursoDocumento(1);
		rd.setExibirPortalPublico(exibirPortalPublico);
		rd.setArquivo(new Arquivo(1));
		rd.getArquivo().setNome(nome);
		rd.getArquivo().setTamanho(tamanho);
		rd.getArquivo().setTipo(RecursoDocumento.TIPO_DOCUMENTO);
		
		return rd;
	}
	
	private List<RecursoDocumento> getListaRecursoDocumento() {
		return new ArrayList<RecursoDocumento>() {{
			add(getRecursoDocumento("exemplo1.pdf", ArquivoUtil.mbyteToByte(1), true));
			add(getRecursoDocumento("exemplo2.doc", ArquivoUtil.mbyteToByte(2), false));
		}};
	}
	
	private FichaAvaliacaoPrograma getFichaPrograma(){
		FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
		
		ficha.setId(1);
		ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
		ficha.getPreenchimentoFicha().setId(1);
		
		return ficha;
	}
}
