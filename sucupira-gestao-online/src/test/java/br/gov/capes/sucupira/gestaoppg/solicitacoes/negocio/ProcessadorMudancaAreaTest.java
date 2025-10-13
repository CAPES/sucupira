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
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.seguranca.dominio.Grupo.Autorizacoes;
import br.gov.capes.arq.seguranca.dominio.Usuario.Grupos;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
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
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

public class ProcessadorMudancaAreaTest extends AbstractSucupiraTeste {
	
	@InjectMocks
	ProcessadorMudancaArea processador;
	
	@Mock
	SolicitacaoCoordenadorDao solicitacaoCoordenadorDao;
	
	@Mock
	CalendarioEventoDao calendarioEventoDao;

	@Mock
	InfoUsuarioBean infoUsuario;
	
	@Mock
	ProcessadorAlteracaoSequencialSolicitacao processadorSequencial;
	
	@Mock
	ProcessadorSolicitacaoDocumento processadorDocumento;
	
	@Mock
	RelacionamentoPessoaDao relacionamentoDao;
	
	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
		final SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		solicitacao.setStatus(new StatusSolicitacao(StatusSolicitacao.PUBLICADA));
		
		when(solicitacaoCoordenadorDao.existeSolicitacaoMudancaAreaPendente(solicitacao.getSolicitacaoAlteracaoPrograma().getPrograma().getId())).thenReturn(false);
		when(calendarioEventoDao.existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_AREA_BASICA)).thenReturn(true);
		when(processadorSequencial.gerarProximoNumeroSequencial(new TipoSolicitacao(TipoSolicitacao.MUDANCA_AREA_BASICA))).thenReturn(1L);
		when(relacionamentoDao.findByPrimaryKey(getSolicitante())).thenReturn(getSolicitante());
		
		UsuarioSucupira usuario = new UsuarioSucupira();
		usuario.setGrupos(new Grupos());
		Grupo g = new Grupo();
		g.setId(Grupo.PRO_REITOR);
		g.setAutorizacoes(new Autorizacoes());
		usuario.addGrupo(g);
		when(infoUsuario.getUsuario()).thenReturn(usuario);
		
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaNula_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados da solicitação de mudança de área básica não informados."));
		
		processador.solicitar(null);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaSemPrograma_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("É necessário selecionar um programa."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		solicitacao.setPrograma(null);
		processador.solicitar(solicitacao);
	}

	@Test
	public final void cadastrar_solicitacaoMudancaAreaSemSolicitante_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Os dados do solicitante não foram informados."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		solicitacao.setRelacionamento(null);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaProgramaEmProjeto_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível solicitar mudança de área básica, pois o programa está em projeto."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(TipoSituacao.PROJETO);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaProgramaEmDesativacao_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível solicitar mudança de área básica, pois o programa está em processo de desativação."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(TipoSituacao.EM_DESATIVACAO);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaProgramaDesativado_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível solicitar mudança de área básica, pois o programa foi desativado."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(TipoSituacao.DESATIVADO);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaCalendarioInativo_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não existe calendário ativo para solicitação de mudança de área básica."));
		
		when(calendarioEventoDao.existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_AREA_BASICA)).thenReturn(false);
		
		processador.solicitar(getSolicitacaoMudancaArea());
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaPendente_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível fazer solicitação de mudança de área básica para este programa, pois, o mesmo já possui uma solicitação pendente."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		solicitacao.setId(0);
		
		when(solicitacaoCoordenadorDao.existeSolicitacaoMudancaAreaPendente(solicitacao.getSolicitacaoAlteracaoPrograma().getPrograma().getId())).thenReturn(true);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaNaoPreenchida_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios da solicitação de mudança de área básica não foram informados."));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		solicitacao.setDescricao(null);
		solicitacao.setTipoOrigemSolicitacao(null);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaJustificativaCaracteresMaximosExcedidos_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode("O campo justificativa pode ter no máximo 4000 caracteres."));
		
		SolicitacaoCoordenador s = getSolicitacaoMudancaArea();
		s.setDescricao(StringUtils.repeat("*", 4001));
		
		processador.solicitar(s);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaAnexoTamanhoSuperior_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode(String.format("Não é possível enviar um arquivo cujo tamanho seja superior a %s MB.", 
															ArquivoUtil.byteToMbyte(SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE))));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
		
		solicitacao.getDocumentos().add(getSolicitacaoDocumento(0, 0, "exemplo.doc", SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE + ArquivoUtil.mbyteToByte(1)));
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastrar_solicitacaoMudancaAreaAnexoExtensaoInvalida_excecao() throws NegocioException, DAOException, ArqException {
		exception.expect(NegocioExceptionMatcher.hasCode(String.format("Não é possível anexar este documento. Extensão inválida. Extensões válidas: %s.", 
															StringUtil.geraStringUnicaSeparadaPorVirgula(SolicitacaoDocumento.EXTENSOES_COMPATIVEIS))));
		
		SolicitacaoCoordenador solicitacao = getSolicitacaoMudancaArea();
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
	
	private SolicitacaoCoordenador getSolicitacaoMudancaArea() {
		SolicitacaoCoordenador solicitacaoMudancaArea = new SolicitacaoCoordenador(1);
		
		solicitacaoMudancaArea.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
		solicitacaoMudancaArea.getSolicitacaoAlteracaoPrograma().setPrograma(new Programa(1));
		solicitacaoMudancaArea.setDocumentos(getListaSolicitacaoDocumento());
		
		solicitacaoMudancaArea.setDescricao("Justificativa");
		solicitacaoMudancaArea.setTipoOrigemSolicitacao(new TipoOrigemSolicitacao(TipoOrigemSolicitacao.INDICACAO_AVALIACAO_QUADRIENAL));
		
		solicitacaoMudancaArea.setTipo(new TipoSolicitacao());
		solicitacaoMudancaArea.getTipo().setId(TipoSolicitacao.MUDANCA_AREA_BASICA);
		
		solicitacaoMudancaArea.setPrograma(new Programa(1));
		solicitacaoMudancaArea.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
		solicitacaoMudancaArea.getPrograma().getSituacaoPrograma().setId(1);
		solicitacaoMudancaArea.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
		
		solicitacaoMudancaArea.setRelacionamento(getSolicitante());
		
		return solicitacaoMudancaArea;
	}
	
	private RelacionamentoPessoa getSolicitante(){
		RelacionamentoPessoa solicitante = new RelacionamentoPessoa(1);
		solicitante.setSubPapel(new PapelPessoa(1));
		solicitante.getSubPapel().setTipoPapel(new TipoPapelPessoa(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA));
		solicitante.getSubPapel().setPessoa(new PessoaFisica(1));
		
		return solicitante;
	}
}