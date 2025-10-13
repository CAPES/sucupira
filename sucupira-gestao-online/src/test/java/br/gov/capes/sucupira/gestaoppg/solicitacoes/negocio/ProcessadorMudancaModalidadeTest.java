package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoOrigemSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.mensagem.MensagemNegocioSolicitacaoMudancaModalidade;

public class ProcessadorMudancaModalidadeTest extends AbstractSucupiraTeste {
	
	@InjectMocks
	ProcessadorMudancaModalidade processador;
	
	@Mock
	SolicitacaoCoordenadorDao solicitacaoCoordenadorDao;
	
	@Mock
	CalendarioEventoDao calendarioEventoDao;

	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
		final SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		solicitacao.setStatus(new StatusSolicitacao(StatusSolicitacao.PUBLICADA));
		
		when(solicitacaoCoordenadorDao.existeSolicitacaoMudancaModalidadePendente(solicitacao.getSolicitacaoAlteracaoPrograma().getPrograma().getId())).thenReturn(false);
		when(calendarioEventoDao.existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_MODALIDADE)).thenReturn(true);
	}

	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeNula_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados da solicitação de mudança de modalidade não informados."));
		
		processador.solicitar(null);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeSemPrograma_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioSolicitacaoMudancaModalidade.MSG595.getMsg()));
		
		processador.solicitar(new SolicitacaoCoordenador());
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeProgramaEmProjeto_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível solicitar mudança de modalidade, pois o programa está em projeto."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(TipoSituacao.PROJETO);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeProgramaEmDesativacao_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível solicitar mudança de modalidade, pois o programa está em processo de desativação."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(TipoSituacao.EM_DESATIVACAO);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeProgramaDesativado_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível solicitar mudança de modalidade, pois o programa foi desativado."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(TipoSituacao.DESATIVADO);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeCalendarioInativo_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioSolicitacaoMudancaModalidade.MSG733.getMsg()));
		
		when(calendarioEventoDao.existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_MODALIDADE)).thenReturn(false);
		
		processador.solicitar(getSolicitacaoMudancaModalidade());
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadePendente_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioSolicitacaoMudancaModalidade.MSG732.getMsg()));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		solicitacao.setId(0);
		
		when(solicitacaoCoordenadorDao.existeSolicitacaoMudancaModalidadePendente(solicitacao.getSolicitacaoAlteracaoPrograma().getPrograma().getId())).thenReturn(true);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeNaoPreenchida_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios da solicitação de mudança de modalidade não foram informados."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		solicitacao.setDescricao(null);
		solicitacao.setTipoOrigemSolicitacao(null);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeJustificativaCaracteresMaximosExcedidos_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("O campo justificativa pode ter no máximo 4000 caracteres."));
		
		SolicitacaoCoordenador s = getSolicitacaoMudancaModalidade();
		s.setDescricao(StringUtils.repeat("*", 4001));
		
		processador.solicitar(s);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeSemDocumentos_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioSolicitacaoMudancaModalidade.MSG597.getMsg()));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		solicitacao.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeAnexoTamanhoSuperior_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioSolicitacaoMudancaModalidade.MSG569.getMsg()));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		
		solicitacao.getDocumentos().add(getSolicitacaoDocumento(0, 0, "exemplo.doc", SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE + ArquivoUtil.mbyteToByte(1)));
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaModalidadeAnexoExtensaoInvalida_excecao() throws ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode(MensagemNegocioSolicitacaoMudancaModalidade.MSG411.getMsg()));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaModalidade();
		solicitacao.getDocumentos().add(getSolicitacaoDocumento(0, 0, "exemplo.pdt", ArquivoUtil.mbyteToByte(1)));
		
		processador.solicitar(solicitacao);
	}
	
	private SolicitacaoDocumento getSolicitacaoDocumento(long idSolicitacaoDocumento, long idArquivo, String nome, long tamanho) {
		SolicitacaoDocumento sd = new SolicitacaoDocumento();
		
		sd.setId(idSolicitacaoDocumento);
		sd.setTipoDocumento(new TipoDocumento(TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO));
		sd.setArquivo(new Arquivo(idArquivo));
		sd.getArquivo().setNome(nome);
		sd.getArquivo().setTamanho(tamanho);
		sd.getArquivo().setTipo(1L);
		
		return sd;
	}
	
	private List<SolicitacaoDocumento> getListaSolicitacaoDocumento() {
		return new ArrayList<SolicitacaoDocumento>() {{
			add(getSolicitacaoDocumento(1, 1, "exemplo1.pdf", ArquivoUtil.mbyteToByte(1)));
			add(getSolicitacaoDocumento(2, 2, "exemplo2.jpg", ArquivoUtil.mbyteToByte(2)));
		}};
	}
	
	private SolicitacaoCoordenador getSolicitacaoMudancaModalidade() {
		SolicitacaoCoordenador solicitacaoMudancaModalidade = new SolicitacaoCoordenador(1);
		
		solicitacaoMudancaModalidade.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
		solicitacaoMudancaModalidade.getSolicitacaoAlteracaoPrograma().setPrograma(new Programa(1));
		solicitacaoMudancaModalidade.setDocumentos(getListaSolicitacaoDocumento());
		
		solicitacaoMudancaModalidade.setDescricao("Justificativa");
		solicitacaoMudancaModalidade.setTipoOrigemSolicitacao(new TipoOrigemSolicitacao(TipoOrigemSolicitacao.INDICACAO_AVALIACAO_QUADRIENAL));
		
		solicitacaoMudancaModalidade.setTipo(new TipoSolicitacao());
		solicitacaoMudancaModalidade.getTipo().setId(TipoSolicitacao.MUDANCA_MODALIDADE);
		
		solicitacaoMudancaModalidade.setPrograma(new Programa(1));
		solicitacaoMudancaModalidade.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
		solicitacaoMudancaModalidade.getPrograma().getSituacaoPrograma().setId(1);
		solicitacaoMudancaModalidade.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
		
		return solicitacaoMudancaModalidade;
	}
}