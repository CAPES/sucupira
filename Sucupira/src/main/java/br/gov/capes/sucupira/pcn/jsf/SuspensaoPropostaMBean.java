package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dto.PropostaProgramaDto;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorSuspensaoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * @author rebeccas
 *
 */
@Named
@ConversationScoped
public class SuspensaoPropostaMBean extends SucupiraMBean<Object> {
	
	private static final long serialVersionUID = 1L;
	
	private final static String LISTAGEM = "/cursos_novos/suspensao/listaPropostaSuspensao";
	private final static String FORM_SUSPENSAO = "/cursos_novos/suspensao/formSuspensao";
	
	private boolean checkNumeroAno;
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkEtapa;
	private boolean checkModalidade;
	private boolean checkModalidadeEnsino;
	private boolean checkCalendario;
	private boolean checkSituacao;
	private boolean checkArea;
	private boolean checkPeriodo;
	private boolean checkAll;
	
	private Long numeroProposta;
	private Integer anoProposta;
	private InstituicaoEnsino ies;
	private String programa;
	private EtapaAvaliacao etapa;
	private ProgramaModalidade modalidade;
	private ModalidadeEnsino modalidadeEnsino;
	private CalendarioCursosNovos calendario;
	private long situacao;
	private AreaAvaliacao areaAvaliacao;
	private Date dataInicial;
	private Date dataFinal;
	private String justificativa;
	private String tipoExibicaoRelatorio;
	
	private boolean isCancelamentoSuspensao;
	
	private List<PropostaProgramaDto> propostas;
	private List<PropostaProgramaDto> propostasSelecionadas;
	
	private PropostaPrograma propostaView;
	
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	@EJB
	private ProcessadorSuspensaoProposta processador;
	
	public void reset(){
		checkNumeroAno = false;
		checkIes = false;
		checkPrograma = false;
		checkEtapa = false;
		checkModalidade = false;
		checkModalidadeEnsino = false;
		checkCalendario = false;
		checkSituacao = false;	
		checkArea = false;
		checkPeriodo = false;
		checkAll = false;
		isCancelamentoSuspensao = false;
		
		numeroProposta = null;
		anoProposta = null;
		ies = new InstituicaoEnsino();
		programa = new String();
		etapa = new EtapaAvaliacao();
		modalidade = new ProgramaModalidade();
		modalidadeEnsino = new ModalidadeEnsino();
		calendario = new CalendarioCursosNovos();
		situacao = 0;
		areaAvaliacao = new AreaAvaliacao();
		dataInicial = null;
		dataFinal = null;
		tipoExibicaoRelatorio = "html";
		
		propostas = new ArrayList<PropostaProgramaDto>();
		propostasSelecionadas = new ArrayList<PropostaProgramaDto>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	public String iniciarListagem(boolean isListagemCancelamento){
		reset();
		iniciarConversacao();
		
		isCancelamentoSuspensao = isListagemCancelamento;
		
		return redirect(LISTAGEM);
	}
	
	public String iniciarSuspensao(){
		
		getListaPropostasSelecionadas();
		
		if(ValidatorUtil.isEmpty(propostasSelecionadas)) {
			addMensagemErro("É necessário selecionar pelo menos uma proposta.");
			return null;
		}
		
		return redirect(FORM_SUSPENSAO);
	}

	private void getListaPropostasSelecionadas() {
		
		for(PropostaProgramaDto p : propostas) {
			if(p.isSelecionado())
				propostasSelecionadas.add(p);
		}
	}
	
	public String suspenderProposta() throws NegocioException, DAOException {
		
		if(!validaSuspensao())
			return null;
		
		List<PropostaPrograma> propostasSuspensao = getPropostasPrograma();
		
		processador.cadastrarSuspensao(propostasSuspensao, justificativa);
		addMensagemInformacao("Proposta(s) suspensa(s) com sucesso.");
		
		return iniciarListagem(false);
	}
	
	public String cancelarSuspensaoProposta() throws NegocioException, DAOException {
		
		getListaPropostasSelecionadas();
		
		if(ValidatorUtil.isEmpty(propostasSelecionadas)) {
			addMensagemErro("É necessário selecionar pelo menos uma proposta.");
			return null;
		}	
		
		List<PropostaPrograma> propostasSuspensao = getPropostasPrograma();
		
		processador.cancelarSuspensao(propostasSuspensao);
		addMensagemInformacao("Suspensão cancelada com sucesso.");
		
		return iniciarListagem(true);
	}

	private List<PropostaPrograma> getPropostasPrograma() {
		List<Long> ids = new ArrayList<>();
		for(PropostaProgramaDto p : propostasSelecionadas)
			ids.add(p.getIdProposta());
		
		List<PropostaPrograma> propostasSuspensao = getDao(PropostaProgramaDao.class).findPropostasById(ids);
		return propostasSuspensao;
	}

	private boolean validaSuspensao() {
		ListaMensagens lista = new ListaMensagens();
		
		confirm.validate(lista);
		ValidatorUtil.validateRequired(justificativa, "Justificativa", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public String cancelar() {
		finalizarConversacao();
		return super.cancelar();
	}
	
	public String consultar() throws Exception {
		
		if(!validaConsulta())
			return null;
		
		if(!isCancelamentoSuspensao || tipoExibicaoRelatorio.equals("html")) {
			carregarDadosListagem();
		} else 
			return gerarXls();
		
		if (propostas.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTAGEM;
		
	}
	
	private String gerarXls() {
		
		List<PropostaProgramaDto> propostas = getDao(PropostaProgramaDao.class).findPropostasSuspensao(checkNumeroAno ? numeroProposta : 0l,
				checkNumeroAno ? anoProposta : 0l, checkIes ? ies.getId() : 0l, checkPrograma ? programa : null,
						checkEtapa ? etapa.getId() : 0l, checkModalidade ? modalidade.getId() : 0l, checkModalidadeEnsino ? modalidadeEnsino.getId() : 0l,
								checkCalendario ? calendario.getId() : 0l, checkSituacao ? situacao : 0l, checkArea ? areaAvaliacao.getId() : 0l,
										checkPeriodo ? dataInicial : null, checkPeriodo ? dataFinal : null, isCancelamentoSuspensao ? true : false, null);
		
		if (propostas.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[] {"Nº/Ano da Proposta", "Programa", "Instituição de Ensino Superior", "Coordenador", "Área de Avaliação",
									"Modalidade", "Situação", "Data da Suspensão", "Justificativa"});
		
		for(PropostaProgramaDto p : propostas) {
			int i = 0;
			
			String[] linhaXLS = new String[9];
			
			linhaXLS[i++] = p.getNumeroAno();
			linhaXLS[i++] = p.getNomePrograma();
			linhaXLS[i++] = p.getNomeSiglaIes();
			linhaXLS[i++] = p.getNomeCoordenador();
			linhaXLS[i++] = p.getNomeAreaAvaliacao();
			linhaXLS[i++] = p.getModalidade();
			linhaXLS[i++] = p.getTpSituacao();
			linhaXLS[i++] = StringUtil.formataData(p.getDtSuspensao());
			linhaXLS[i++] = p.getJustificativaSuspensao();  
			
			linhas.add(linhaXLS);
		}
		
		SucupiraTempFile tempFile;
		try {
			tempFile = XlsUtil.gerarXLSFile(linhas);
			realizarDownloadArquivo(tempFile, "xlsx", "relatório_propostas_suspensas");
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return null;
		
		
		
	}

	private boolean validaConsulta() {
		ListaMensagens erros = new ListaMensagens();
		
		if(checkNumeroAno && numeroProposta == 0 && anoProposta == 0) {
			ValidatorUtil.validateRequiredFiltroBusca(numeroProposta, "Número da Proposta", erros);
			ValidatorUtil.validateRequiredFiltroBusca(anoProposta, "Ano da Proposta", erros);
		}
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(ies.getId(), "Instituição de Ensino Superior", erros);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", erros);
		
		if(checkEtapa)
			ValidatorUtil.validateRequiredFiltroBusca(etapa.getId(), "Etapa", erros);
		
		if(checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(modalidade.getId(), "Modalidade", erros);
		
		if(checkModalidadeEnsino)
			ValidatorUtil.validateRequiredFiltroBusca(modalidadeEnsino.getId(), "Modalidade de Ensino", erros);
		
		if(checkCalendario)
			ValidatorUtil.validateRequiredFiltroBusca(calendario.getId(), "Calendário", erros);
		
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", erros);
		
		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao.getId(), "Área de Avaliação", erros);
		
		if(checkPeriodo) {
			if(ValidatorUtil.isEmpty(dataInicial) && ValidatorUtil.isEmpty(dataFinal)) 
				erros.addErro("Período da Solicitação: campo selecionado deve ser de preenchimento obrigatório.");
			if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal)) 
				ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período da Solicitação", erros);
		}
			
		addMensagens(erros);	
		return erros.isEmpty();
	}

	public void carregarDadosListagem() {
		
		propostas = getDao(PropostaProgramaDao.class).findPropostasSuspensao(checkNumeroAno ? numeroProposta : 0l,
				checkNumeroAno ? anoProposta : 0l, checkIes ? ies.getId() : 0l, checkPrograma ? programa : null,
						checkEtapa ? etapa.getId() : 0l, checkModalidade ? modalidade.getId() : 0l, checkModalidadeEnsino ? modalidadeEnsino.getId() : 0l,
								checkCalendario ? calendario.getId() : 0l, checkSituacao ? situacao : 0l, checkArea ? areaAvaliacao.getId() : 0l,
										checkPeriodo ? dataInicial : null, checkPeriodo ? dataFinal : null, isCancelamentoSuspensao ? true : false, getPaginacao());
		
	}
	
	public void visualizar() throws DAOException {
		Long idProposta = getParameterLong("proposta");
		
		getGenericDao().checkExitencia(PropostaPrograma.class, idProposta);
		
		propostaView = getDao(PropostaProgramaDao.class).findPropostasById(Arrays.asList(idProposta)).get(0);
	}
	
	public Collection<SelectItem> getAreasAvaliacao() {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao(), "id", "nome");
	}
	
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS, 0l, 0l), "id", "nmEtapaAvaliacao");
	}
	
	public Collection<SelectItem> getCalendarios() throws Exception {
		return toSelectItens(getDao(CalendarioCursosNovosDao.class).findAll(), "id", "denominacao");
	}
	
	public Collection<SelectItem> getSituacoesProposta() {
		List<SelectItem> itens = new ArrayList<>();
		
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO, TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_CTC, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_CTC_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISE_AREA_ESTORNADA, TipoSituacaoProposta.ANALISE_AREA_ESTORNADA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISE_RECONSIDERACAO_CTC_ESTORNADA, TipoSituacaoProposta.ANALISE_RECONSIDERACAO_CTC_ESTORNADA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISE_RECONSIDERACAO_ESTORNADA, TipoSituacaoProposta.ANALISE_RECONSIDERACAO_ESTORNADA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISE_CTC_ESTORNADA, TipoSituacaoProposta.ANALISE_CTC_ESTORNADA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.EM_ANALISE_MERITO, TipoSituacaoProposta.EM_ANALISE_MERITO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.EM_DILIGENCIA, TipoSituacaoProposta.EM_DILIGENCIA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.EM_DILIGENCIA_A_AREA, TipoSituacaoProposta.EM_DILIGENCIA_A_AREA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.EM_DILIGENCIA_PROGRAMA, TipoSituacaoProposta.EM_DILIGENCIA_PROGRAMA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.EM_DILIGENCIA_TECNICA, TipoSituacaoProposta.EM_DILIGENCIA_TECNICA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO, TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR, TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.MUDANCA_AREA_AVALIACAO, TipoSituacaoProposta.MUDANCA_AREA_AVALIACAO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.MUDANCAO_AREA_AVALIACAO_CTC, TipoSituacaoProposta.MUDANCAO_AREA_AVALIACAO_CTC_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC, TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO, TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA, TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.PENDENTE_ANALISE_CTC, TipoSituacaoProposta.PENDENTE_ANALISE_CTC_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO, TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO, TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA, TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO, TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.ESTORNADA_ANALISE_TECNICA, TipoSituacaoProposta.ESTORNADA_ANALISE_TECNICA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.RECUSADA_ADMISSIBILIDADE, TipoSituacaoProposta.RECUSADA_ADMISSIBILIDADE_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA_DESC));
//		itens.add(new SelectItem(TipoSituacaoProposta.RECUSADA_CAPES, TipoSituacaoProposta.RECUSADA_CAPES_DESC));
//		itens.add(new SelectItem(TipoSituacaoProposta.RECUSADA_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_PRO_REITORIA_DESC));
//		itens.add(new SelectItem(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
//		itens.add(new SelectItem(TipoSituacaoProposta.PROPOSTA_SOLICITADA_CANCELAMENTO, TipoSituacaoProposta.PROPOSTA_SOLICITADA_CANCELAMENTO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.RETORNADA_PRO_REITORIA, TipoSituacaoProposta.RETORNADA_PRO_REITORIA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO, TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.VALIDADO_TECNICAMENTE, TipoSituacaoProposta.VALIDADO_TECNICAMENTE_DESC));
		itens.add(new SelectItem(TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS, TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS_DESC));
		
		return itens;
	}
	
	public String getDescricaoOperacao() {
		return isCancelamentoSuspensao ? "Listar/Cancelar Suspensão" : "Suspender Proposta de Curso Novo";
	}
	
	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}
	
	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}
	
	public boolean isCheckIes() {
		return checkIes;
	}
	
	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}
	
	public boolean isCheckPrograma() {
		return checkPrograma;
	}
	
	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}
	
	public boolean isCheckEtapa() {
		return checkEtapa;
	}
	
	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}
	
	public boolean isCheckModalidade() {
		return checkModalidade;
	}
	
	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}
	
	public boolean isCheckModalidadeEnsino() {
		return checkModalidadeEnsino;
	}
	
	public void setCheckModalidadeEnsino(boolean checkModalidadeEnsino) {
		this.checkModalidadeEnsino = checkModalidadeEnsino;
	}
	
	public boolean isCheckCalendario() {
		return checkCalendario;
	}
	
	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}
	
	public boolean isCheckSituacao() {
		return checkSituacao;
	}
	
	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}
	
	public boolean isCheckArea() {
		return checkArea;
	}
	
	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}
	
	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}
	
	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}
	
	public Long getNumeroProposta() {
		return numeroProposta;
	}
	
	public void setNumeroProposta(Long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}
	
	public Integer getAnoProposta() {
		return anoProposta;
	}
	
	public void setAnoProposta(Integer anoProposta) {
		this.anoProposta = anoProposta;
	}
	public InstituicaoEnsino getIes() {
		return ies;
	}
	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}
	public String getPrograma() {
		return programa;
	}
	public void setPrograma(String programa) {
		this.programa = programa;
	}
	public EtapaAvaliacao getEtapa() {
		return etapa;
	}
	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}
	public ProgramaModalidade getModalidade() {
		return modalidade;
	}
	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}
	public ModalidadeEnsino getModalidadeEnsino() {
		return modalidadeEnsino;
	}
	public void setModalidadeEnsino(ModalidadeEnsino modalidadeEnsino) {
		this.modalidadeEnsino = modalidadeEnsino;
	}
	public CalendarioCursosNovos getCalendario() {
		return calendario;
	}
	public void setCalendario(CalendarioCursosNovos calendario) {
		this.calendario = calendario;
	}
	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}
	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}
	public Date getDataInicial() {
		return dataInicial;
	}
	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}
	public Date getDataFinal() {
		return dataFinal;
	}
	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
	}

	public List<PropostaProgramaDto> getPropostas() {
		return propostas;
	}

	public void setPropostas(List<PropostaProgramaDto> propostas) {
		this.propostas = propostas;
	}

	public boolean isCheckAll() {
		return checkAll;
	}

	public void setCheckAll(boolean checkAll) {
		this.checkAll = checkAll;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public List<PropostaProgramaDto> getPropostasSelecionadas() {
		return propostasSelecionadas;
	}

	public void setPropostasSelecionadas(List<PropostaProgramaDto> propostasSelecionadas) {
		this.propostasSelecionadas = propostasSelecionadas;
	}

	public PropostaPrograma getPropostaView() {
		return propostaView;
	}

	public void setPropostaView(PropostaPrograma propostaView) {
		this.propostaView = propostaView;
	}

	public boolean isCancelamentoSuspensao() {
		return isCancelamentoSuspensao;
	}

	public void setCancelamentoSuspensao(boolean isCancelamentoSuspensao) {
		this.isCancelamentoSuspensao = isCancelamentoSuspensao;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}


}
