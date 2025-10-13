package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.io.FilenameUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoOrigemSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.mensagem.MensagemNegocioHomologacaoMudancaModalidade;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorMudancaModalidade;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * @author Gabriel Rodrigues
 *
 */
@Named
@SessionScoped
public class HomologarMudancaModalidadeMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador {
	
	public static final String HOMOLOGAR = "coletaOnline_mudancaModalidade_homologar";
	public static final String LISTAR = "coletaOnline_mudancaModalidade_listar";
	
	public static final String HOMOLOGACAO = "/portais/ies/mudanca_modalidade/formHomologar";
	public static final String COMPROVANTE = "/portais/ies/mudanca_modalidade/comprovanteHomologacao";
	
	@EJB
	private ProcessadorMudancaModalidade processador;
	
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	@Inject
	private SolicitacaoCoordenadorDao solicitacaoCoordenadorDao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private InstituicaoEnsino ies;
	private Programa programa;
	private List<SolicitacaoCoordenador> solicitacoes;
	
	private boolean checkNumeroAno;
	private boolean checkTipoSolicitacao;
	private boolean checkAreaAvaliacao;
	private boolean checkSituacaoSolicitacao;
	private boolean checkPeriodo;
	private boolean checkModalidade;
	
	private long numero;
	private long ano;
	private TipoSolicitacao tipoSolicitacao;
	private AreaAvaliacao areaAvaliacao;
	private long situacaoSolicitacao;
	private Date dataInicioPeriodo;
	private Date dataFimPeriodo;
	private ProgramaModalidade modalidade;
	
	private ProgramaInstituicaoEnsino programaIes;
	private ProgramaModalidade modalidadeDestino;
	private UploadedFile anexoSolicitacao;
	
	private void reset() {
		obj = new SolicitacaoCoordenador();
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		obj.setTipoOrigemSolicitacao(new TipoOrigemSolicitacao());
		
		ies = new InstituicaoEnsino();
		programa = new Programa();
		solicitacoes = new ArrayList<SolicitacaoCoordenador>();
		
		checkNumeroAno = false;
		checkTipoSolicitacao = true;
		checkAreaAvaliacao = false;
		checkSituacaoSolicitacao = false;
		checkPeriodo = false;
		checkModalidade = false;
		
		numero = 0;
		ano = 0;
		tipoSolicitacao = new TipoSolicitacao();
		areaAvaliacao = new AreaAvaliacao();
		situacaoSolicitacao = 0;
		dataInicioPeriodo = null;
		dataFimPeriodo = null;
		modalidade = new ProgramaModalidade();
		
		programaIes = new ProgramaInstituicaoEnsino();
		modalidadeDestino = new ProgramaModalidade();
		anexoSolicitacao = null;
	}

	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(HOMOLOGAR,LISTAR);
		
		reset();
		
		consultador.reset();
		consultador.setConsultador(this);
		consultador.verificaHomologacao();
		
		if(isModuloProReitor()) {
			consultador.setRenderedIes(true);
			
			if(getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
				consultador.setIes(getUsuarioLogado().getIes());
				consultador.setCheckIes(true);
				consultador.setDisabledIes(true);
			} else {
				consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
				consultador.setCheckIes(false);
				consultador.setDisabledIes(false);
			}
			
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.ENVIADA);
		} else if (isModuloGestaoPPG()) {
			if(consultador.isHomologacao()) {
				consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
				consultador.setSituacaoAux(StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO);
			}
		} else if (isModuloCoordenadorArea()) {
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
			
			consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultador.setCheckAreaAvaliacao(true);
			consultador.setDisabledArea(true);
		}
		
		if(consultador.isHomologacao()){
			consultador.setRenderedSituacao(false);
			consultador.setCheckSituacao(true);
		}
		
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		consultador.setTipo(TipoSolicitacao.MUDANCA_MODALIDADE);
		
		if(consultador.isHomologacao())
			return consultador.consultar();
		else
			return consultador.redirectConsulta();
	}
	
	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		obj = getGenericDao().findByPrimaryKey(SolicitacaoCoordenador.class, obj.getId());
		obj.setSolicitacaoAlteracaoPrograma(solicitacaoCoordenadorDao.findByPrimaryKey(obj).getSolicitacaoAlteracaoPrograma());
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		if (obj.getSolicitacaoAlteracaoPrograma() != null)
			obj.setPrograma(obj.getSolicitacaoAlteracaoPrograma().getPrograma());
		
		obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getPrograma().getId(), obj.getIes().getId()));
		
		carregarDocumentos();
		
		return HOMOLOGACAO;
	}
	
	private void carregarDocumentos() throws ArqException {
		List<SolicitacaoDocumento> documentos = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", obj.getId());
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		for (SolicitacaoDocumento d : documentos) {
			try {
				Arquivo a = arquivoMBean.getArquivo(d.getIdDocumento());
				d.setArquivo(a);
				obj.getDocumentos().add(d);
			} catch (Exception e) {
				throw new ArqException(e);
			}
		}
	}
	
	public String homologar() throws NegocioException, DAOException, ArqException, Exception {
		checkTransacao(HOMOLOGAR);
		
		valida();
		
		processador.homologar(obj);
		
		if (obj.getStatus().isAutorizado())
			addMensagemInformacao("A solicitação de mudança de modalidade de programa foi autorizada e enviada com sucesso.");
		if (obj.getStatus().isPendenteAvaliacaoCoordAreaAvaliacaoProg())
			addMensagemInformacao("A solicitação de mudança de modalidade de programa foi enviada para análise do coordenador de área de avaliação do programa.");
		if (obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg())
			addMensagemInformacao("A solicitação de mudança de modalidade de programa foi enviada para a CAPES homologar.");
		if (obj.getStatus().isHomologado())
			addMensagemInformacao("A solicitação de mudança de modalidade de programa foi homologada com sucesso.");
		
		return gerarComprovante();
	}
	
	public String retornar() throws DAOException, ArqException {
		checkTransacao(HOMOLOGAR);
		
		valida();
		
		processador.retornar(obj);
		addMensagemInformacao(MensagemNegocioHomologacaoMudancaModalidade.MSG034.getMsg());
		
		return gerarComprovante();
	}
	
	public String recusar() throws DAOException, ArqException {
		checkTransacao(HOMOLOGAR);
		
		valida();
		
		processador.recusar(obj);
		addMensagemInformacao(MensagemNegocioHomologacaoMudancaModalidade.MSG035.getMsg());
		
		return gerarComprovante();
	}
	
	public String retornarArea() throws DAOException, ArqException {
		checkTransacao(HOMOLOGAR);
		
		valida();
		
		processador.retornarArea(obj);
		addMensagemInformacao("A solicitação de mudança de modalidade foi retornada para a área com sucesso.");
		
		return gerarComprovante();
	}
	
	private void valida() throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getObservacao(), "Justificativa", erros);
		
		confirm.validate(erros);
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private String gerarComprovante() {
		return COMPROVANTE;
	}
	
	public void anexarArquivoSolicitacao() throws NegocioException, IOException {
		validaAnexo();
		
		Arquivo arquivo = new Arquivo(anexoSolicitacao);
		SolicitacaoDocumento solicitacaoDocumento = new SolicitacaoDocumento();
		solicitacaoDocumento.setArquivo(arquivo);
		solicitacaoDocumento.setTipoDocumento(new TipoDocumento(TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO));
		
		obj.getDocumentos().add(solicitacaoDocumento);
	}
	
	public void removerArquivoSolicitacao(Arquivo documento) {
		Iterator<SolicitacaoDocumento> i = obj.getDocumentos().iterator();
		while (i.hasNext()) {
			if (isMesmoConteudoArquivo(i.next().getArquivo(), documento)) {
				i.remove();
				break;
			}
		}
	}
	
	private boolean isMesmoConteudoArquivo(Arquivo a, Arquivo b){
		if (a.getId() > 0 && b.getId() > 0)
			return a.equals(b);
		
		return a.getNome().equalsIgnoreCase(b.getNome()) && a.getTamanho() == b.getTamanho() && a.getTipo() == b.getTipo();
	}

	private void validaAnexo() throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		if (ValidatorUtil.isNotEmpty(anexoSolicitacao)) {
			if (anexoSolicitacao.getSize() > SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
				erros.addErro(MensagemNegocioHomologacaoMudancaModalidade.MSG562.getMsg());
			
			String extensao = FilenameUtils.getExtension(anexoSolicitacao.getName()).toLowerCase();
			if (!SolicitacaoDocumento.EXTENSOES_COMPATIVEIS.contains(extensao))
				erros.addErro(MensagemNegocioHomologacaoMudancaModalidade.MSG564.getMsg());

			validaExistenciaDocumento(erros);
		} else
			erros.addErro(MensagemNegocioHomologacaoMudancaModalidade.MSG563.getMsg());
		
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validaExistenciaDocumento(ListaMensagens erros) {
		for (SolicitacaoDocumento sd : obj.getDocumentos()) {
			if (anexoSolicitacao.getName().equalsIgnoreCase(sd.getArquivo().getNome()) && anexoSolicitacao.getSize() == sd.getArquivo().getTamanho()) {
				erros.addErro("O arquivo já foi associado anteriormente.");
				break;
			}
		}
	}
	
	public long getQtdHomologacoesPendentesProReitor() {
		return solicitacaoCoordenadorDao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_MODALIDADE, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	public long getQtdHomologacoesPendentesCoordArea() {
		return solicitacaoCoordenadorDao.qtdSolicitacoesHomologacaoMudancaNomeProgramaCursoCoordenadorArea(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), 
			TipoSolicitacao.MUDANCA_MODALIDADE, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
	}
	
	public long getQtdHomologacoesPendentesDAV() {
		return solicitacaoCoordenadorDao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.MUDANCA_MODALIDADE);
	}
	
	public boolean isMostraBotaoRetornarArea() {
		if (obj.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO)
			return true;
		return false;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<SolicitacaoCoordenador> getSolicitacoes() {
		return solicitacoes;
	}

	public void setSolicitacoes(List<SolicitacaoCoordenador> solicitacoes) {
		this.solicitacoes = solicitacoes;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckTipoSolicitacao() {
		return checkTipoSolicitacao;
	}

	public void setCheckTipoSolicitacao(boolean checkTipoSolicitacao) {
		this.checkTipoSolicitacao = checkTipoSolicitacao;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckSituacaoSolicitacao() {
		return checkSituacaoSolicitacao;
	}

	public void setCheckSituacaoSolicitacao(boolean checkSituacaoSolicitacao) {
		this.checkSituacaoSolicitacao = checkSituacaoSolicitacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
	}

	public TipoSolicitacao getTipoSolicitacao() {
		return tipoSolicitacao;
	}

	public void setTipoSolicitacao(TipoSolicitacao tipoSolicitacao) {
		this.tipoSolicitacao = tipoSolicitacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public long getSituacaoSolicitacao() {
		return situacaoSolicitacao;
	}

	public void setSituacaoSolicitacao(long situacaoSolicitacao) {
		this.situacaoSolicitacao = situacaoSolicitacao;
	}

	public Date getDataInicioPeriodo() {
		return dataInicioPeriodo;
	}

	public void setDataInicioPeriodo(Date dataInicioPeriodo) {
		this.dataInicioPeriodo = dataInicioPeriodo;
	}

	public Date getDataFimPeriodo() {
		return dataFimPeriodo;
	}

	public void setDataFimPeriodo(Date dataFimPeriodo) {
		this.dataFimPeriodo = dataFimPeriodo;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}

	public ProgramaModalidade getModalidadeDestino() {
		return modalidadeDestino;
	}

	public void setModalidadeDestino(ProgramaModalidade modalidadeDestino) {
		this.modalidadeDestino = modalidadeDestino;
	}

	public UploadedFile getAnexoSolicitacao() {
		return anexoSolicitacao;
	}

	public void setAnexoSolicitacao(UploadedFile anexoSolicitacao) {
		this.anexoSolicitacao = anexoSolicitacao;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
}