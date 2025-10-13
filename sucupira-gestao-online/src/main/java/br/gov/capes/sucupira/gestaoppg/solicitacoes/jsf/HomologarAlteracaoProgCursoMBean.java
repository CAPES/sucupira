package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoAlteracaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoAlteracaoProgCurso;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a homologação da solicitação de alteração de curso/programa.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarAlteracaoProgCursoMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	private final static String HOMOLOGACAO = "/portais/ies/mudanca_nome_data/formHomologar";
	
	private final static String COMPROVANTE = "/portais/ies/mudanca_nome_data/comprovanteHomologacao";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;
	
	private final static int MAX_FILE_SIZE = 10485760; //10 MB
	
	/** Responsável  pelas consultas referente a solicitação feita pelo coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private SolicitacaoAlteracaoCursoDao daoAlteracaoCurso;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Responsável pelas validações de regra referente a solicitação de alteração de 
	 * Programa/Curso */
	@Inject 
	private ProcessadorSolicitacaoAlteracaoProgCurso processador;
	
	/** Realiza as validações de informações de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsável pelas consultas gerais das solicitações de coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	private Arquivo arquivoSolicitacaoAlteracao;
	
	/** Indica o arquivo da Portaria do CNE anexado no momento da Homologação pela DAV */
	private UploadedFile anexoPortariaCNE;
	
	private Arquivo arquivoPortariaCNE;
	
	/**
	 * Indica qual é a operação selecionada: homologar, recusar ou retornar
	 */
	
	/**
	 * Construtor padrão
	 */
	public HomologarAlteracaoProgCursoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SolicitacaoCoordenador();
		anexoPortariaCNE = null;
		arquivoPortariaCNE = null;
		arquivoSolicitacaoAlteracao = null;
	}
	
	/**
	 * Retorna a quantidade de solicitações de alteração de nome do programa pendentes de 
	 * homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesCapesMudancaNomePrograma() {
		return dao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.MUDANCA_NOME_PROGRAMA);
	}
	
	/**
	 * Retorna a quantidade de solicitações de alteração de nome do programa 
	 * pendentes de homomologação pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesProReitorMudancaNomePrograma() {
		return dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_NOME_PROGRAMA, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	/**
	 * Retorna a quantidade de solicitações de alteração de nome do curso pendentes de 
	 * homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesCapesMudancaNomeCurso() {
		return dao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.MUDANCA_NOME_CURSO);
	}
	
	/**
	 * Retorna a quantidade de solicitações de alteração de nome do curso pendentes de 
	 * homologação pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesProReitorMudancaNomeCurso(){
		return getDao(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_NOME_CURSO, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	/**
	 * Retorna a quantidade de solicitações de alteração de data de ínicio do curso pendentes de 
	 * homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesCapesMudancaDataCurso() {
		return dao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO);
	}
	
	/**
	 * Retorna a quantidade de solicitações de alteração de data de ínicio do curso pendentes de 
	 * homomologação pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesProReitorMudancaDataCurso() {
		return dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	/**
	 * Retorna a quantidade de solicitações de alteração de nome e área de avaliação curso pendentes de 
	 * homomologação pelo coordenador
	 * 
	 * @return
	 */
	public long getHomologacoesCoordenadorAreaMudancaNomeCurso(){
		return dao.qtdSolicitacoesHomologacaoMudancaNomeProgramaCursoCoordenadorArea(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), 
				TipoSolicitacao.MUDANCA_NOME_CURSO, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
	}
	
	/**
	 * Retorna a quantidade de solicitações de alteração de nome e programa de curso pendentes de 
	 * homomologação pelo coordenador
	 *  
	 * @return
	 */
	public long getHomologacoesCoordenadorAreaMudancaNomePrograma(){
		return dao.qtdSolicitacoesHomologacaoMudancaNomeProgramaCursoCoordenadorArea(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), 
				TipoSolicitacao.MUDANCA_NOME_PROGRAMA, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
	}
	
	/**
	 * Define qual o tipo da solicitação
	 */
	private void defineTipoSolicitacao(){
		if(getParameter("tipo").equalsIgnoreCase("mudancaNomePrograma"))
			obj.setTipo(TipoSolicitacao.MUDANCA_NOME_PROGRAMA);
		else if(getParameter("tipo").equalsIgnoreCase("mudancaNomeCurso"))
			obj.setTipo(TipoSolicitacao.MUDANCA_NOME_CURSO);
		else if(getParameter("tipo").equalsIgnoreCase("mudancaDataCurso"))
			obj.setTipo(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO);
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao("portais.proReitor.homologarMudancaNomeData",
				"gestaoppg.homologacoes.homologarMudancaNomeData",
				"portais.coordAreaAvaliacao.homologarMudancaNomeData",
				"gestaoppg_homologacoes_homologarMudancaNomeData_listar","portais.proReitor.homologarDadosColeta");
		
		reset();
		defineTipoSolicitacao();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.verificaHomologacao();
		
		if(consultador.isHomologacao()){
			consultador.setRenderedSituacao(false);
			consultador.setCheckSituacao(true);
		}
		
		if(isModuloProReitor()){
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
		}else if(isModuloGestaoPPG()){
			if(consultador.isHomologacao()) {
				consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
				consultador.setSituacaoAux(StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO);
			}
				
		} else if(isModuloCoordenadorArea()) {
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
			consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultador.setCheckAreaAvaliacao(true);
			consultador.setDisabledArea(true);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(obj.getTipo().getId());
		consultador.setDisabledTipo(true);
		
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
		checkTransacao("portais.proReitor.homologarMudancaNomeData", 
				"gestaoppg.homologacoes.homologarMudancaNomeData", 
				"gestaoppg_homologacoes_homologarMudancaNomeData_listar", "portais.proReitor.homologarDadosColeta");
		
		iniciarOperacao();
		
		if(obj.getTipo().isMudancaNomePrograma()){
			obj.setSolicitacaoAlteracaoPrograma(dao.findByPrimaryKey(obj).getSolicitacaoAlteracaoPrograma());
			obj.setPrograma(obj.getSolicitacaoAlteracaoPrograma().getPrograma());
			obj.getPrograma().setCursos(null);
			obj.getPrograma().setNovoNome(obj.getSolicitacaoAlteracaoPrograma().getNomeNovoPrograma());
		}
		else if(obj.getTipo().isMudancaDataCurso()){
			obj.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(obj.getId()));
			obj.setPrograma(obj.getSolicitacaoAlteracaoCurso().iterator().next().getCurso().getPrograma());
			obj.getPrograma().setCursos(new ArrayList<Curso>());
			
			HashMap<Long, ArrayList<Portaria>> mapPortarias = getDao(PortariaDao.class).findByCurso(SucupiraUtil.getIdsObjetos(obj.getSolicitacaoAlteracaoCurso(), "curso.id"));
			for(SolicitacaoAlteracaoCurso solAltCurso : obj.getSolicitacaoAlteracaoCurso()){
				Curso c = solAltCurso.getCurso();
				c.setSelecionado(true);
				c.setPortarias(mapPortarias.get(c.getId()));
				c.setNovaDataInicioFuncionamento(solAltCurso.getNovaDataFuncionamento());
				obj.getPrograma().getCursos().add(c);
				
				Collection<SolicitacaoAlteracaoCurso> solicitacoes = daoAlteracaoCurso.findByCurso(
						c.getId(), TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, StatusSolicitacao.HOMOLOGADA);
				for(SolicitacaoAlteracaoCurso sol : solicitacoes) {
					if(sol.getNovaDataFuncionamento() != null)
						c.setInicioFuncionamento(sol.getNovaDataFuncionamento());
				}
			}
		}
		else if(obj.getTipo().isMudancaNomeCurso()){
			obj.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(obj.getId()));			
			obj.setPrograma(obj.getSolicitacaoAlteracaoCurso().iterator().next().getCurso().getPrograma());
			obj.getPrograma().setCursos(new ArrayList<Curso>());
			for(SolicitacaoAlteracaoCurso solAltCurso : obj.getSolicitacaoAlteracaoCurso()){
				Curso c = solAltCurso.getCurso();
				c.setSelecionado(true);
				c.setNovoNome(solAltCurso.getNomeNovoCurso());
				c.setNome(solAltCurso.getNomeAntigoCurso());
				obj.getPrograma().getCursos().add(solAltCurso.getCurso());
			}
		}
		
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		
		obj.getPrograma().setCoordenadorPrograma(
				getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(
						obj.getPrograma().getId(), obj.getIes().getId()));
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		obj.setDescricao(getDao(SolicitacaoCoordenadorDao.class).findById(obj.getId()));
		
		carregarDocumentos();
		
		return redirect(HOMOLOGACAO);
	}
	
	/**
	 * Método responsável pelo carregamento de documentos associados a Solicitação
	 * 
	 * @throws ArqException
	 */
	private void carregarDocumentos() throws ArqException {
		List<SolicitacaoDocumento> documentos = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", obj.getId());
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		for (SolicitacaoDocumento d : documentos) {
			try {
				if (d.getTipoDocumento().getId() == TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO) {
					arquivoSolicitacaoAlteracao = arquivoMBean.getArquivo(d.getIdDocumento());
					d.setArquivo(arquivoSolicitacaoAlteracao);
					obj.getDocumentos().add(d);
				} if (d.getTipoDocumento().getId() == TipoDocumento.ATO_NORMATIVO) {
					arquivoPortariaCNE = arquivoMBean.getArquivo(d.getIdDocumento());
					d.setArquivo(arquivoPortariaCNE);
					obj.getDocumentos().add(d);
				}
			} catch (Exception e) {
				throw new ArqException(e);
			}
		}
	}
	
	/**
	 * Responsável por recuperar as solicitações de mudança de nome de programa 
	 * pendentes de homologação pelo coordenador da área de avaliação do programa
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SolicitacaoCoordenador> getSolicitacoesMudancaNomeProgramaPendentesCoordenadorAreaPrograma() throws DAOException{
		Long idAreaAvaliacao = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId();
		return dao.findSolicitacoesMudancaNomeDataProgramaCurso(null,idAreaAvaliacao, null, TipoSolicitacao.MUDANCA_NOME_PROGRAMA, 
				new long[]{StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO}, null, null, null);
	}
	
	
	/**
	 * Responsável por recuperar as solicitações de mudança de nome de curso 
	 * pendentes de homologação pelo coordenador da área de avaliação do programa
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SolicitacaoCoordenador> getSolicitacoesMudancaNomeCursoPendentesCoordenadorAreaPrograma() throws DAOException{
		Long idAreaAvaliacao = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId();
		return dao.findSolicitacoesMudancaNomeDataProgramaCurso(null,idAreaAvaliacao, null, TipoSolicitacao.MUDANCA_NOME_CURSO, 
				new long[]{StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO}, null, null, null);
	}
	

	/**
	 * Responsável realizar a homologação da solicitação de alteração do curso/programa
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String homologar() throws Exception{
		try {
			checkTransacao("portais.proReitor.homologarMudancaNomeData", 
					"gestaoppg.homologacoes.homologarMudancaNomeData","portais.proReitor.homologarDadosColeta");
			
			if(!validate())
				return null;
			
			if(getUsuarioLogado().proReitor() && isModuloProReitor()){
				processador.autorizar(obj);
				addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
						" foi autorizada e enviada com sucesso.");
			} else{
				
				if(obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg()){
					processador.homologar(obj);
					addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
							" foi homologada com sucesso.");
					
				} else if (obj.getStatus().isAutorizado() ) {
					
					if(obj.getTipo().getId() != TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO) {
						processador.enviarParaAnaliseCoordenadorAreaAvaliacaoPrograma(obj);
						addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
								" foi enviada para análise do coordenador de área de avaliação do programa.");
					} else {
						processador.homologar(obj);
						addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
								" foi homologada com sucesso.");
					}
					
					
					
				} 
				else if (isModuloCoordenadorArea() && !isModuloGestaoPPG() && !obj.getStatus().isAutorizado()) {
					
					processador.enviarParaCapesHomologarMudancaNome(obj);
					addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
							" foi enviada para a CAPES homologar.");					
				}
			}
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por retornar uma solicitação de alteração do curso/programa
	 * 
	 * @return
	 */
	public String retornar() throws NegocioException, DAOException{
		try {
			checkTransacao("portais.proReitor.homologarMudancaNomeData", 
					"gestaoppg.homologacoes.homologarMudancaNomeData");
			
			if(!validate())
				return null;			
			
			if((obj.getTipo().isMudancaNomePrograma() || obj.getTipo().isMudancaNomeCurso()) &&
					getUsuarioLogado().isUsuarioInGrupo(Grupo.GESTOR_CAPES, Grupo.GESTOR_DAV_CGAA, Grupo.GESTOR_DAV_CGI, Grupo.GESTOR_DAV_CGPA ) && 
					obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg()) {
				processador.retornarParaCoordenadorAreaAvaliacao(obj);
			} else {
				processador.retornar(obj);
			}			
			
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
					" foi retornada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * 
	 * Indica se deve ser mostrado o botão RETORNAR que leva a solicitação para ser homologada 
	 * novamente pelo coordenador de área de avaliação
	 * 
	 * @return
	 */
	public boolean isMostrarBotaoRetornarCAPES() {
		 if((obj.getTipo().isMudancaNomePrograma() || obj.getTipo().isMudancaNomeCurso()) &&
				 getUsuarioLogado().isUsuarioInGrupo(Grupo.GESTOR_CAPES, Grupo.GESTOR_DAV_CGAA, Grupo.GESTOR_DAV_CGI, Grupo.GESTOR_DAV_CGPA ) && 
				 obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg()) {
			 return true;
		 }
		 return false;
	}
	
	/**
	 * Responsável por recusar uma solicitação de alteração do curso/programa
	 * 
	 * @return
	 */
	public String recusar() throws NegocioException, DAOException{
		try {
			checkTransacao("portais.proReitor.homologarMudancaNomeData", 
					"gestaoppg.homologacoes.homologarMudancaNomeData");
			
			if(!validate())
				return null;
			
			processador.recusar(obj);
			
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
					" foi recusada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(!isModuloGestaoPPG())
			ValidatorUtil.validateRequired(obj.getObservacao(), "Descrição", lista);
		
		if(!ValidatorUtil.isEmpty(obj.getObservacao()))
			ValidatorUtil.validateMaxCaracteres(obj.getObservacao(), 4000, "Descrição", lista);
		
		if (isMostrarAnexoPortaria() && ((getParameterLong("operacao") == OPERACAO_RECUSAR) || getParameterLong("operacao") == OPERACAO_RETORNAR)) {
			if (ValidatorUtil.isNotEmpty(arquivoPortariaCNE)) {
				if (getParameterLong("operacao") == OPERACAO_RECUSAR)
					lista.addErro("Não é possível recusar uma proposta de Alteração de Programa/Curso anexando um Documento da Portaria do CNE.");
				else
					lista.addErro("Não é possível retornar uma proposta de Alteração de Programa/Curso anexando um Documento da Portaria do CNE.");
			}
		}
			
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Responsável por gerar o comprovante da homologação
	 * 
	 * @return
	 */
	private String gerarComprovante(){
		return redirect(COMPROVANTE);
	}
	
	/**
	 * Responsável por gerar o comprovante de homologação
	 * 
	 * @return
	 */
	public boolean isApenasVisualizar(){
		if(!consultador.isHomologacao())
			return true;
		if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && obj.getStatus().isRetornada())
			return false;
		if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && obj.getStatus().isEnviado())
			return false;
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && (obj.getStatus().isAutorizado()||obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg()))
			return false;
		else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) && obj.getStatus().isPendenteAvaliacaoCoordAreaAvaliacaoProg()) {
			return false;
		} else
			return true;
	}
	
	/**
	 * Responsável por exibir o botão retornar
	 * 
	 * @return
	 */
	public boolean isMostrarBotaoRetornar() {

		
		//homologarAlteracaoProgCursoMBean.obj.status.autorizado or  homologarAlteracaoProgCursoMBean.obj.status.pendenteAvaliacaoCoordAreaAvaliacaoProg
		
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && obj.getStatus().isEnviado()) {
			return true;
		} else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getStatus().isAutorizado()) {
			return true;
		} else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) && obj.getStatus().isPendenteAvaliacaoCoordAreaAvaliacaoProg()) {
			return true;
		}
		
		
		return false;
	}
	
	/**
	 * Responsável por exibir o botaão recusar
	 * 
	 * @return
	 */
	public boolean isMostrarBotaoRecusar(){
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg())
			return true;
		return isMostrarBotaoRetornar();
	}
	
	public boolean isMostrarAnexoPortaria() {
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg() 
				&& (obj.getTipo().isMudancaNomeCurso() || obj.getTipo().isMudancaNomePrograma()))
			return true;
		return false;
	}
	
	private Arquivo anexarArquivo(UploadedFile anexo) throws IOException {
		if(anexo == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return null;
		}
		
		if(!validaExtensao(anexo)){
			addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
			return null;
		}
		
		if(anexo.getSize() > MAX_FILE_SIZE){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 10 MB.");
			return null;
		}
		
		return new Arquivo(anexo);
	}
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar
	 * 
	 * @param anexo
	 * @return
	 */
	public boolean validaExtensao(UploadedFile anexo){
		List<String> extensoes = new ArrayList<String>();
		extensoes.add("txt");
		extensoes.add("doc");
		extensoes.add("docx");
		extensoes.add("odt");
		extensoes.add("pdf");
		extensoes.add("jpeg");
		extensoes.add("jpg");
		extensoes.add("png");
		extensoes.add("gif");
		extensoes.add("bmp");
		
		for(String extensao : extensoes)
			if(anexo.getName().toLowerCase().endsWith(extensao))
				return true;
		
		return false;
	}
	
	/**
	 * Método responsável pelo anexo de arquivos
	 * 
	 * @throws Exception
	 */
	public void anexarArquivoPortariaCNE() throws Exception {
		arquivoPortariaCNE = anexarArquivo(anexoPortariaCNE);
		
		if (isExisteArquivoPortariaCNE()) {
			SolicitacaoDocumento solicitacaoDocumento = new SolicitacaoDocumento();
			solicitacaoDocumento.setArquivo(arquivoPortariaCNE);
			solicitacaoDocumento.setSolicitacao(obj);
			solicitacaoDocumento.setTipoDocumento(new TipoDocumento(TipoDocumento.ATO_NORMATIVO));
			obj.getDocumentos().add(solicitacaoDocumento);
		}
	}
	
	/**
	 *  Responsável por remover um arquivo anexado 
	 * @throws Exception 
	 */
	public void removerAnexoPortariaCNE() {
		for (int i=0; obj.getDocumentos().size() > i; i++) {
			SolicitacaoDocumento sd = obj.getDocumentos().get(i);
			if ((sd.getArquivo().getNome() == arquivoPortariaCNE.getNome()) && sd.getArquivo().getTamanho() == arquivoPortariaCNE.getTamanho()) {
				obj.getDocumentos().remove(i);
				break;
			}
		}
		arquivoPortariaCNE = null;
	}
	
	/**
	 * Retorna o título da solicitação de acordo com o seu tipo
	 * 
	 * @return
	 */
	public String getTituloSolicitacao() {
		if(obj.getTipo().isMudancaNomePrograma())
			return "Mudança de Nome do Programa";
		else if(obj.getTipo().isMudancaNomeCurso())
			return "Mudança de Nome do Curso";
		else if(obj.getTipo().isMudancaDataCurso())
			return "Mudança de Data de Início do Curso";
		else
			return "";
	}
	
	/**
	 * Retorna a descrição do link localizado abaixo do comprovante de homologação
	 * 
	 * @return
	 */
	public String getDescricaoLink() {
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR))
			return "Portal da Instituição de Ensino";
		else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))
			return "Gestão de Programas";
		else
			return "";
	}
	
	/**
	 * Retorna a operação de homologar
	 * 
	 * @return
	 */
	public int getOperacaoHomologar(){
		return OPERACAO_HOMOLOGAR;
	}
	
	/**
	 * Retorna a operação de recusar
	 * 
	 * @return
	 */
	public int getOperacaoRecusar(){
		return OPERACAO_RECUSAR;
	}
	
	/**
	 * Retorna a operação de retornar
	 * 
	 * @return
	 */
	public int getOperacaoRetornar(){
		return OPERACAO_RETORNAR;
	}
	
	public boolean isExisteArquivoSolicitacao() {
		return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
	}
	
	public boolean isExisteArquivoPortariaCNE() {
		return ValidatorUtil.isNotEmpty(arquivoPortariaCNE);
	}

	public Arquivo getArquivoSolicitacaoAlteracao() {
		return arquivoSolicitacaoAlteracao;
	}

	public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {
		this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;
	}

	public UploadedFile getAnexoPortariaCNE() {
		return anexoPortariaCNE;
	}

	public void setAnexoPortariaCNE(UploadedFile anexoPortariaCNE) {
		this.anexoPortariaCNE = anexoPortariaCNE;
	}

	public Arquivo getArquivoPortariaCNE() {
		return arquivoPortariaCNE;
	}

	public void setArquivoPortariaCNE(Arquivo arquivoPortariaCNE) {
		this.arquivoPortariaCNE = arquivoPortariaCNE;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}

}
