package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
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
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.ModalidadeEnsinoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoOrigemSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.mensagem.MensagemNegocioSolicitacaoMudancaModalidade;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorMudancaModalidade;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

@Named
@SessionScoped
public class SolicitarMudancaModalidadeMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador {
	
	public static final String TRANSACAO = "coletaOnline_mudancaModalidade_solicitar";

	public static final String VIEW = "/portais/coord_programa/mudanca_modalidade/viewSolicitacao";
	public static final String LISTAGEM = "/portais/coord_programa/mudanca_modalidade/consultaSolicitacao";
	public static final String SOLICITACAO = "/portais/coord_programa/mudanca_modalidade/formSolicitacao";
	public static final String COMPROVANTE_SOLICITACAO = "/portais/coord_programa/mudanca_modalidade/comprovanteSolicitacao";

	@EJB
	private ProcessadorMudancaModalidade processador;
	
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	@Inject
	private CalendarioEventoDao calendarioEventoDao;
	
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
	
	private boolean disableTipoSolicitacao;
	
	private long numero;
	private long ano;
	private TipoSolicitacao tipoSolicitacao;
	private AreaAvaliacao areaAvaliacao;
	private long situacaoSolicitacao;
	private Date dataInicioPeriodo;
	private Date dataFimPeriodo;
	private ProgramaModalidade modalidade;
	
	private long numeroConsulta;
	private long anoConsulta;
	private long idTipoSolicitacaoConsulta;
	private long idAreaAvaliacaoConsulta;
	private long idSituacaoSolicitacaoConsulta;
	private Date dataInicioPeriodoConsulta;
	private Date dataFimPeriodoConsulta;
	private long idModalidadeConsulta;
	
	private ProgramaInstituicaoEnsino programaIes;
	private ProgramaModalidade modalidadeDestino;
	private UploadedFile anexoSolicitacao;
	
	private boolean isMudancaModalidadeEnsino;
	private boolean isMudancaModalidade;
	private ModalidadeEnsino novaModalidade;
	
	private void reset() {
		obj = new SolicitacaoCoordenador();
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		obj.setTipoOrigemSolicitacao(new TipoOrigemSolicitacao());
		
		ies = new InstituicaoEnsino();
		programa = new Programa();
		solicitacoes = new ArrayList<SolicitacaoCoordenador>();
		
		disableTipoSolicitacao = true;
		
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
		novaModalidade = new ModalidadeEnsino();
		isMudancaModalidadeEnsino = isMudancaModalidade = false;
		
		programaIes = new ProgramaInstituicaoEnsino();
		modalidadeDestino = new ProgramaModalidade();
		anexoSolicitacao = null;
	}
	
	private void resetDadosConsulta() {
		numeroConsulta = 0;
		anoConsulta = 0;
		idTipoSolicitacaoConsulta = 0;
		idAreaAvaliacaoConsulta = 0;
		idSituacaoSolicitacaoConsulta = 0;
		dataInicioPeriodoConsulta = null;
		dataFimPeriodoConsulta = null;
		idModalidadeConsulta = 0;
		
		solicitacoes = new ArrayList<SolicitacaoCoordenador>();
	}
	
	public String iniciarSolicitacao() throws NegocioException {
		checkTransacao(TRANSACAO);
		
		ProgramaInstituicaoEnsino progIesAtual = null;
		if(isModuloCoordenadorPrograma()) {			
			progIesAtual = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();
		} else {
			progIesAtual = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();			
		}
		
		if( ValidatorUtil.isEmpty( progIesAtual.getPrograma() ) ) {
			addMensagemErro("É necessário selecionar um programa.");
			return null;
		}
			
		reset();		
		validaDadosObrigatoriosIniciar();		
		populaDadosSolicitacao();
		validaRegrasNegocioIniciarSolicitacao(programaIes);
		
		return SOLICITACAO;
	}
	
	private void validaDadosObrigatoriosIniciar() throws NegocioException {
		if(isModuloCoordenadorPrograma()) {		
			if(ValidatorUtil.isEmpty(getUsuarioLogado().getCoordenador().getProgramaIes()) ) {
				throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG595.getMsg());
			}			
		} else {
			if(ValidatorUtil.isEmpty(getMBean(PortalColetaOnlineMBean.class).getProgramaIes())) {
				throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG595.getMsg());
			}
		}
	}

	private void populaDadosSolicitacao() {
		if(isModuloCoordenadorPrograma()) {
			programaIes = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();
			obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getCoordenador().getRelacionamento()));
			obj.setProgramaInstituicaoEnsino(programaIes);
		} else {
			programaIes = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();
			RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
			relPessoa.setId(getUsuarioLogado().getProReitor().getId());
			obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
			obj.setProgramaInstituicaoEnsino(programaIes);
		}
		
		if(ValidatorUtil.isNotEmpty(obj.getProgramaInstituicaoEnsino().getPrograma())) {
			obj.getProgramaInstituicaoEnsino().getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
		}else {
			obj.getProgramaInstituicaoEnsino().setPrograma(obj.getSolicitacaoAlteracaoPrograma().getPrograma());
			obj.getProgramaInstituicaoEnsino().getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
		}
		
		if(ValidatorUtil.isNotEmpty(obj.getPrograma().getModalidade())) {
			modalidadeDestino.setId(ProgramaModalidade.getModalidadeDestino(obj.getPrograma().getModalidade().getId()));
			modalidadeDestino = getGenericDao().findByPrimaryKey(ProgramaModalidade.class, modalidadeDestino.getId());
		}
	}
	
	public String solicitar() throws DAOException, ArqException {
		checkTransacao(TRANSACAO);
		
		validaSolicitar();
		populaDadosCadastro();
		
		processador.solicitar(obj);
		addMensagemInformacao(MensagemNegocioSolicitacaoMudancaModalidade.MSG734.getMsg());
		
		return COMPROVANTE_SOLICITACAO;
	}
	
	public String reenviar() throws NegocioException, DAOException, ArqException {
		checkTransacao(TRANSACAO);
		
		validaSolicitar();
		obj.setObservacao(obj.getDescricao());
		
		if(ValidatorUtil.isNotEmpty(obj.getSolicitacaoAlteracaoPrograma().getModalidadeDestino())
				&& ValidatorUtil.isNotEmpty(obj.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem()))
			isMudancaModalidade = true;
		
		processador.reEnviar(obj);
		addMensagemInformacao("A solicitação de mudança de modalidade do programa foi reenviada com sucesso.");
		
		return COMPROVANTE_SOLICITACAO;
	}
	
	public String iniciarConsulta() {
		checkTransacao(TRANSACAO);
		
		reset();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		populaDadosIesPrograma();
		
		consultador.setTipo(TipoSolicitacao.MUDANCA_MODALIDADE);
		tipoSolicitacao = getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.MUDANCA_MODALIDADE);
		
		return LISTAGEM;
	}

	private void populaDadosIesPrograma() {
		if(isModuloCoordenadorPrograma()) { 
			ies = getUsuarioLogado().getCoordenador().getProgramaIes().getInstituicaoEnsino();
			programa = ((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor())
			ies = getUsuarioLogado().getProReitor().getIesAtual();
	}
	
	public String consultar() {
		if (!validarConsulta())
			return null;
		
		carregarDadosListagem();
		
		if (solicitacoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	private boolean validarConsulta() {
		erros = new ListaMensagens();
		
		resetDadosConsulta();
		
		if (checkNumeroAno) {
			if (ValidatorUtil.isEmpty(numero) && ValidatorUtil.isEmpty(ano))
				erros.addErro("Número/Ano Recurso: Deve-se preencher, ao menos, um dos campos para realizar a consulta.");
			else {
				numeroConsulta = numero;
				anoConsulta = ano;
			}
		}
			
		if (checkTipoSolicitacao && ValidatorUtil.validateRequiredFiltroBusca(tipoSolicitacao, "Tipo da Solicitação", erros))
			idTipoSolicitacaoConsulta = tipoSolicitacao.getId();
			
		if (checkAreaAvaliacao && ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros))
			idAreaAvaliacaoConsulta = areaAvaliacao.getId();
		
		if (checkSituacaoSolicitacao && ValidatorUtil.validateRequiredFiltroBusca(situacaoSolicitacao, "Situação", erros))
			idSituacaoSolicitacaoConsulta = situacaoSolicitacao;
		
		if (checkPeriodo) {
			if (ValidatorUtil.isNotEmpty(dataInicioPeriodo) && ValidatorUtil.isNotEmpty(dataFimPeriodo)) {
				if(ValidatorUtil.validateCampoDate(dataInicioPeriodo, "Data Inicial", erros) && ValidatorUtil.validateCampoDate(dataFimPeriodo, "Data Final", erros)){
					ValidatorUtil.validaDatasNoPeriodoInformado(dataInicioPeriodo, dataFimPeriodo, "Período da Solicitação", erros);
					ValidatorUtil.validaOrdemTemporalDatas(dataInicioPeriodo, dataFimPeriodo, true, "Período da Solicitação", erros);
					
					dataInicioPeriodoConsulta = dataInicioPeriodo;
					dataFimPeriodoConsulta = dataFimPeriodo;
				}
			} else if (ValidatorUtil.isNotEmpty(dataInicioPeriodo)) {
				if(ValidatorUtil.validateCampoDate(dataInicioPeriodo, "Data Inicial", erros))
					dataInicioPeriodoConsulta = dataInicioPeriodo;
			} else if (ValidatorUtil.isNotEmpty(dataFimPeriodo)) {
				if(ValidatorUtil.validateCampoDate(dataFimPeriodo, "Data Final", erros))
					dataFimPeriodoConsulta = dataFimPeriodo;
			} else {
				erros.addErro("Período da Solicitação: É necessário informar uma data de início e/ou de fim válida para o período selecionado.");
			}
		}
		
		if (checkModalidade && ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
			idModalidadeConsulta = modalidade.getId();
			
		if (!erros.isEmpty()) {
			addMensagens(erros);
			return false;
		}
		
		return true;
	}

	@Override
	public void carregarDadosListagem() {
		solicitacoes = solicitacaoCoordenadorDao.findSolicitacoesByTipoSolicitacao(Arrays.asList(TipoSolicitacao.MUDANCA_MODALIDADE, TipoSolicitacao.MUDANCA_MODALIDADE_ENSINO), ies.getId(), programa.getId(), numeroConsulta, anoConsulta, idAreaAvaliacaoConsulta, 
			idSituacaoSolicitacaoConsulta, dataInicioPeriodoConsulta, dataFimPeriodoConsulta, idModalidadeConsulta, getPaginacao());
	}
	
	public String iniciarReenvio(SolicitacaoCoordenador solicitacao) throws ArqException {
		populaDadosSolicitacaoExistente(solicitacao);
		
		return SOLICITACAO;
	}
	

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		populaDadosSolicitacaoExistente(obj);
		
		if (consultador.isView())
			return VIEW;
		return SOLICITACAO;
	}
	
	public String visualizar(SolicitacaoCoordenador solicitacao) throws ArqException {
		populaDadosSolicitacaoExistente(solicitacao);
		populaDadosSolicitacao();
		
		return VIEW;
	}
	
	private void populaDadosSolicitacaoExistente(SolicitacaoCoordenador solicitacao) throws ArqException {
		obj = getGenericDao().findByPrimaryKey(SolicitacaoCoordenador.class, solicitacao.getId());
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(obj.getPrograma().getId()));
		carregarDocumentos();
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

	private void populaDadosCadastro() {
		SolicitacaoAlteracaoPrograma s = new SolicitacaoAlteracaoPrograma();
		s.setPrograma(programaIes.getPrograma());
		s.setAreaAntiga(programaIes.getPrograma().getAreaConhecimento());
		s.setSolicitacao(obj);
		
		if(isMudancaModalidadeEnsino && isMudancaModalidade) {
			s.setModalidadeOrigem(programaIes.getPrograma().getModalidade());
			s.setModalidadeDestino(modalidadeDestino);
			s.setMundancaModalidadeEnsino(isMudancaModalidadeEnsino);
			s.setModalidadeEnsinoOrigem(programaIes.getPrograma().getModalidadeEnsino());
			s.setModalidadeEnsinoDestino(novaModalidade);
			s.getModalidadeEnsinoDestino().setNome(ModalidadeEnsino.getDescricaoModalidade(novaModalidade.getId()));
			s.setMudancaModalidade(true);
		}else if(isMudancaModalidadeEnsino && !isMudancaModalidade){
			s.setMundancaModalidadeEnsino(isMudancaModalidadeEnsino);
			s.setModalidadeEnsinoOrigem(programaIes.getPrograma().getModalidadeEnsino());
			s.setModalidadeEnsinoDestino(novaModalidade);
			s.getModalidadeEnsinoDestino().setNome(ModalidadeEnsino.getDescricaoModalidade(novaModalidade.getId()));
			s.setMudancaModalidade(false);
		} else if(!isMudancaModalidadeEnsino && isMudancaModalidade) {
			s.setModalidadeOrigem(programaIes.getPrograma().getModalidade());
			s.setModalidadeDestino(modalidadeDestino);
			s.setMudancaModalidade(true);
		}
		
		obj.setObservacao(obj.getDescricao());
		obj.setSolicitacaoAlteracaoPrograma(s);
		obj.setTipoOrigemSolicitacao(getGenericDao().findByPrimaryKey(TipoOrigemSolicitacao.class, obj.getTipoOrigemSolicitacao().getId()));
	}

	private void validaSolicitar() throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", erros);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", erros);
		
		if(!isAlterar()) {
		
			if(isMudancaModalidadeEnsino && ValidatorUtil.isEmpty(novaModalidade.getId()))
			erros.addErro("Modalidade de Ensino: Campo de preenchimento obrigatório.");
		
			if(isMudancaModalidade && ValidatorUtil.isEmpty(obj.getTipoOrigemSolicitacao().getId()))
				erros.addErro("Origem da Solicitação: Campo de preenchimento obrigatório.");
			
			if(!isMudancaModalidade && !isMudancaModalidadeEnsino)
				erros.addErro("Tipo de Modalidade: Campo de preenchimento obrigatório.");
			
//			ValidatorUtil.validateRequiredData(obj.getDataMudanca(), "Data da Mudança", erros);
//			ValidatorUtil.validaDataAnteriorDataAtual(obj.getDataMudanca(), "Data da Mudança", erros);
		}
		
		if (ValidatorUtil.isEmpty(obj.getDocumentos()))
			erros.addErro(MensagemNegocioSolicitacaoMudancaModalidade.MSG597.getMsg());
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		
		confirm.validate(erros);
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validaRegrasNegocioIniciarSolicitacao(ProgramaInstituicaoEnsino progIes) throws NegocioException {
		if (ValidatorUtil.isEmpty(progIes.getPrograma()))
			throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG595.getMsg());
		
		if (progIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmProjeto())
			throw new NegocioException("Não é possível solicitar mudança de modalidade, pois o programa está em projeto.");
		
		if (progIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao())
			throw new NegocioException("Não é possível solicitar mudança de modalidade, pois o programa está em processo de desativação.");
		
		if (progIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isDesativado())
			throw new NegocioException("Não é possível solicitar mudança de modalidade, pois o programa foi desativado.");
		
		if (!calendarioEventoDao.existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_MODALIDADE))
			throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG733.getMsg());
		
		if (solicitacaoCoordenadorDao.existeSolicitacaoMudancaModalidadePendente(progIes.getPrograma().getId()))
			throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG732.getMsg());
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
				erros.addErro(MensagemNegocioSolicitacaoMudancaModalidade.MSG569.getMsg());
			
			String extensao = FilenameUtils.getExtension(anexoSolicitacao.getName()).toLowerCase();
			if (!SolicitacaoDocumento.EXTENSOES_COMPATIVEIS.contains(extensao))
				erros.addErro(MensagemNegocioSolicitacaoMudancaModalidade.MSG411.getMsg());

			validaExistenciaDocumento(erros);
		} else
			erros.addErro(MensagemNegocioSolicitacaoMudancaModalidade.MSG597.getMsg());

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
	
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class), "id", "nome");
	}	
	
	public Collection<SelectItem> getModalidadesEnsino() throws Exception {
		return toSelectItens(getDao(ModalidadeEnsinoDao.class).getModalidadesDisponiveisParaMudanca(getProgramaIes().getPrograma().getModalidadeEnsino().getId()), "id", "nome");
	}

	public Collection<SelectItem> getTiposOrigemSolicitacao() {
		return toSelectItens(getGenericDao().findAll(TipoOrigemSolicitacao.class), "id", "nome");
	}
	
	public Collection<SelectItem> getSituacoes() throws Exception {
		return toSelectItens(StatusSolicitacao.getSituacoes(), "status", "descricao");
	}
	
	public boolean isMostrarAvisoBolsas() {
		if (obj.getPrograma().getModalidade().isAcademica())
			return true;
		return false;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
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

	public boolean isDisableTipoSolicitacao() {
		return disableTipoSolicitacao;
	}

	public void setDisableTipoSolicitacao(boolean disableTipoSolicitacao) {
		this.disableTipoSolicitacao = disableTipoSolicitacao;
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

	public long getNumeroConsulta() {
		return numeroConsulta;
	}

	public void setNumeroConsulta(long numeroConsulta) {
		this.numeroConsulta = numeroConsulta;
	}

	public long getAnoConsulta() {
		return anoConsulta;
	}

	public void setAnoConsulta(long anoConsulta) {
		this.anoConsulta = anoConsulta;
	}

	public long getIdTipoSolicitacaoConsulta() {
		return idTipoSolicitacaoConsulta;
	}

	public void setIdTipoSolicitacaoConsulta(long idTipoSolicitacaoConsulta) {
		this.idTipoSolicitacaoConsulta = idTipoSolicitacaoConsulta;
	}

	public long getIdAreaAvaliacaoConsulta() {
		return idAreaAvaliacaoConsulta;
	}

	public void setIdAreaAvaliacaoConsulta(long idAreaAvaliacaoConsulta) {
		this.idAreaAvaliacaoConsulta = idAreaAvaliacaoConsulta;
	}

	public long getIdSituacaoSolicitacaoConsulta() {
		return idSituacaoSolicitacaoConsulta;
	}

	public void setIdSituacaoSolicitacaoConsulta(long idSituacaoSolicitacaoConsulta) {
		this.idSituacaoSolicitacaoConsulta = idSituacaoSolicitacaoConsulta;
	}

	public Date getDataInicioPeriodoConsulta() {
		return dataInicioPeriodoConsulta;
	}

	public void setDataInicioPeriodoConsulta(Date dataInicioPeriodoConsulta) {
		this.dataInicioPeriodoConsulta = dataInicioPeriodoConsulta;
	}

	public Date getDataFimPeriodoConsulta() {
		return dataFimPeriodoConsulta;
	}

	public void setDataFimPeriodoConsulta(Date dataFimPeriodoConsulta) {
		this.dataFimPeriodoConsulta = dataFimPeriodoConsulta;
	}

	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}

	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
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

	public long getSituacaoSolicitacao() {
		return situacaoSolicitacao;
	}

	public void setSituacaoSolicitacao(long situacaoSolicitacao) {
		this.situacaoSolicitacao = situacaoSolicitacao;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}

	public ModalidadeEnsino getNovaModalidade() {
		return novaModalidade;
	}

	public void setNovaModalidade(ModalidadeEnsino novaModalidade) {
		this.novaModalidade = novaModalidade;
	}

	public boolean isMudancaModalidadeEnsino() {
		return isMudancaModalidadeEnsino;
	}

	public void setMudancaModalidadeEnsino(boolean isMudancaModalidadeEnsino) {
		this.isMudancaModalidadeEnsino = isMudancaModalidadeEnsino;
	}

	public boolean isMudancaModalidade() {
		return isMudancaModalidade;
	}

	public void setMudancaModalidade(boolean isMudancaModalidade) {
		this.isMudancaModalidade = isMudancaModalidade;
	}

}