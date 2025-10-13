package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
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
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoAlteracaoProgCurso;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a solicitação de alteração de curso/programa
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class SolicitarAlteracaoProgCursoMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	private final static String SOLICITACAO = "/portais/coord_programa/mudanca_nome_data/formSolicitacao";
	
	private final static String COMPROVANTE = "/portais/coord_programa/mudanca_nome_data/comprovanteSolicitacao";

	private final static int MAX_FILE_SIZE = 10485760; //10MB
	
	/** Responsável pelas consultas de solicitações feita pelo coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Responsável pelas validações de regra de negócio referentes a solicitação de alteração
	 * de progrmam de Curso */
	@EJB
	private ProcessadorSolicitacaoAlteracaoProgCurso processador;
	
	/** Representa a validação de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas ações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Indica o consulta geral de solicitações feita pelo coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Indica o arquivo anexado no momento da Solicitação de Alteração */
	private UploadedFile anexoSolicitacaoAlteracao;
	
	private Arquivo arquivoSolicitacaoAlteracao;
	
	private Arquivo arquivoPortariaCNE;
	
	/**
	 * Construtor padrão
	 */
	public SolicitarAlteracaoProgCursoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset() {
		obj = new SolicitacaoCoordenador();
		anexoSolicitacaoAlteracao = null;
		arquivoSolicitacaoAlteracao = null;
		arquivoPortariaCNE = null;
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
	
	/**
	 * Responsável por inicializar uma solicitação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarSolicitacao() throws DAOException{
		checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");
		
		defineTipoSolicitacao();
		
		ProgramaInstituicaoEnsino progIesAtual = null;
		if(isModuloCoordenadorPrograma()) {			
			progIesAtual = (ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes();
		} else {
			progIesAtual = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();			
		}
		
		if( ValidatorUtil.isEmpty( progIesAtual.getPrograma() ) ) {
			addMensagemErro("É necessário selecionar um programa.");
			return null;
		}
		
		if(progIesAtual.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao()){
			addMensagemErro("Não é possível solicitar a alteração, pois o programa está em processo de desativação.");
			return null;
		}
		
		if(obj.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_PROGRAMA){
			if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_NOME_PROGRAMA)){
				addMensagemErro("Não existe um calendário ativo para a solicitação de mudança de nome do programa.");
				return null;
			}
			
		}
		else{
			if(obj.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_CURSO){
				if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_NOME_CURSO)){
					addMensagemErro("Não existe um calendário ativo para a solicitação de mudança de nome do curso.");
					return null;
				}
			}
			else{
				if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_DATA_INICIO_CURSO)){
					addMensagemErro("Não existe um calendário ativo para a solicitação de mudança de data de início do curso.");
					return null;
				}
			}
		}
		
		Programa programa = getGenericDao().findByPrimaryKey(Programa.class, progIesAtual.getPrograma().getId());
		programa.getCursos().iterator();
		
		if(!validarCursosPrograma(programa)){
			addMensagemErro("Não é possível solicitar mudança de data de início do curso, pois não há cursos em funcionamento no programa.");
			return null;
		}
		iniciarOperacao();
		reset();
		consultador.reset();
				
		defineTipoSolicitacao();
				
		obj.setIes(progIesAtual.getInstituicaoEnsino());
		
		obj.setPrograma(programa);
		
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
				
		return redirect(SOLICITACAO);

	}

	/**
	 * Verifica se o curso passado como parâmetro está com a situação 'Em funcionamento'.
	 * @param c
	 * @return
	 */
	private boolean isSituacaoValidaCursoMudancaDataInicio(Curso c){
		return (c.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.EM_FUNCIONAMENTO || c.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.PROJETO);
	}
	
	/**
	 * Realiza a validação dos programas por tipo da solicitação.
	 * @param p
	 * @return
	 */
	private boolean validarCursosPrograma(Programa p){
		if ( obj.getTipo().getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO ) {
			
			List<Curso> cursos = new ArrayList<Curso>();
			
			for(Curso c : p.getCursos()) {
	 			if(!c.isDesativado() && isSituacaoValidaCursoMudancaDataInicio(c))
					cursos.add(c);
			}
			p.setCursos(cursos);
			//Verifica se existe algum curso com situação permitida para a solicitação.
			if(p.getCursos() == null || p.getCursos().isEmpty())
				return false;
		}
		return true;
	}
	
	/**
	 * Responsável por solicitar a alteração de um curso/programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 */
	public String cadastrar() throws DAOException,ArqException, Exception{
		try {
			checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");
			
			if(isModuloCoordenadorPrograma()) {
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
				obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
			} else if(isModuloProReitor()) {
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				relPessoa.setId(getUsuarioLogado().getProReitor().getId());
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
				obj.setProgramaInstituicaoEnsino(null);
			}			
						
			if (!validate())
				return null;				
			
			obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			processador.solicitar(obj);
			
			if(obj.getTipo().isMudancaNomePrograma())
				addMensagemInformacao("A solicitação de mudança de nome do programa foi enviada com sucesso.");
			else if(obj.getTipo().isMudancaNomeCurso())
				addMensagemInformacao("A solicitação de mudança de nome do curso foi enviada com sucesso.");
			else if(obj.getTipo().isMudancaDataCurso())
				addMensagemInformacao("A solicitação de mudança de data de ínicio do Curso foi enviada com sucesso.");
			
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
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(obj.getTipo().isMudancaNomePrograma()){
			ValidatorUtil.validateRequired(obj.getPrograma().getNovoNome(), "Novo Nome do Programa", lista);
			ValidatorUtil.validateMaxCaracteres(obj.getPrograma().getNovoNome(), 255, "Novo Nome do Programa", lista);
			
			if(!ValidatorUtil.isEmpty(obj.getPrograma().getNovoNome()) && 
					obj.getPrograma().getNome().trim().equals(obj.getPrograma().getNovoNome().trim())){
				lista.addErro("O nome informado para o programa deve ser diferente do atual.");
			}
		}else if(obj.getTipo().isMudancaNomeCurso() || obj.getTipo().isMudancaDataCurso()){
			if(!existeCursoSelecionado())
				lista.addErro("É necessário selecionar no mínimo um curso.");
			
			if(obj.getTipo().isMudancaNomeCurso()){
				for(Curso c : obj.getPrograma().getCursos()){
					if(c.isSelecionado()){
						ValidatorUtil.validateRequired(c.getNovoNome(), "Novo Nome do Curso", lista);
						ValidatorUtil.validateMaxCaracteres(c.getNovoNome(), 255, "Novo Nome do Programa", lista);
						
						if(!ValidatorUtil.isEmpty(c.getNovoNome()) && c.getNome().trim().equals(c.getNovoNome().trim()))
							lista.addErro("O nome informado para o curso deve ser diferente do atual.");
					}
				}
			} else if(obj.getTipo().isMudancaDataCurso()){
				for(Curso c : obj.getPrograma().getCursos()){
					if(c.isSelecionado()){
						ValidatorUtil.validateRequired(c.getNovaDataInicioFuncionamento(), "Nova Data de Início", lista);

						if(!ValidatorUtil.isEmpty(c.getNovaDataInicioFuncionamento()) && 
							c.getNovaDataInicioFuncionamento().equals(c.getInicioFuncionamento()))
							lista.addErro("A data de início informada deve ser diferente da atual.");
						
						if(!isAlterar() && !dao.existeSolicitacaoAlteracaoCursoByCursoTipoSolicitacaoStatus(c.getId(), 
								TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, true, 
								new ArrayList<Integer>() {
									{add(StatusSolicitacao.HOMOLOGADA);}
								}) ){
							lista.addErro("Não é possível solicitar mudança de data de início do curso, pois não há solicitação de início de funcionamento homologada.");

						}
						
						if(!isAlterar() &&  dao.existeSolicitacaoAlteracaoCursoByCursoTipoSolicitacaoStatus(c.getId(), 
								TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, false, 
								new ArrayList<Integer>() {
									{add(StatusSolicitacao.HOMOLOGADA);
									add(StatusSolicitacao.RECUSADA);}
								}) ){
							lista.addErro("Não é possível solicitar mudança de data de início do curso, pois existe uma solicitação de mudança pendente de homologação.");
						}
					}
				}
			}
		}
		
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", lista);
		
		if(obj.getTipo().isMudancaNomePrograma() || obj.getTipo().isMudancaNomeCurso())
			ValidatorUtil.validateRequired(arquivoSolicitacaoAlteracao, "Anexo da Solicitação de Alteração", lista);

		if (ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao) && arquivoSolicitacaoAlteracao.getTamanho() > MAX_FILE_SIZE)			
			lista.addErro("Não é possível anexar um arquivo cujo tamaho seja superior a 10MB");
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por gerar o comprovante da solicitação
	 * 
	 * @return
	 */
	private String gerarComprovante(){
		return redirect(COMPROVANTE);
	}
	
	/**
	 * Realiza a consulta 
	 */
	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");
		
		reset();
		
		defineTipoSolicitacao();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.setRenderedIes(false);
		consultador.setCheckIes(true);
		
		if(isModuloCoordenadorPrograma()) { 
			consultador.setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());
		} else if(isModuloProReitor()) {
			consultador.setIes(getUsuarioLogado().getProReitor().getIesAtual());
			consultador.setCheckIes(true);
		}
		
		consultador.setRenderedPrograma(false);
		consultador.setCheckPrograma(true);
		
		if(isModuloCoordenadorPrograma()) {
			consultador.setPrograma((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor()) {
			consultador.setCheckPrograma(false);
		}
		
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		
		if(obj.getTipo().isMudancaNomePrograma())
			consultador.setTipo(TipoSolicitacao.MUDANCA_NOME_PROGRAMA);
		else if(obj.getTipo().isMudancaNomeCurso())
			consultador.setTipo(TipoSolicitacao.MUDANCA_NOME_CURSO);
		else if(obj.getTipo().isMudancaDataCurso())
			consultador.setTipo(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO);
		
		return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	/**
	 * Encerra a consulta
	 */
	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");
		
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
			for(SolicitacaoAlteracaoCurso solAltCurso : obj.getSolicitacaoAlteracaoCurso()){
				Curso c = solAltCurso.getCurso();
				c.setSelecionado(true);
			//	c.setNovoNome(solAltCurso.getNomeNovoCurso());
				if(solAltCurso.getAntigaDataFuncionamento() != null )
					c.setInicioFuncionamento(solAltCurso.getAntigaDataFuncionamento());
				else c.setInicioFuncionamento(null);
				c.setNovaDataInicioFuncionamento(solAltCurso.getNovaDataFuncionamento());
				obj.getPrograma().getCursos().add(solAltCurso.getCurso());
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
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		carregarDocumentos();
		
		return redirect(SOLICITACAO);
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
	 * Responsável por reenviar uma solicitação
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String reEnviar() throws DAOException,ArqException, NegocioException, Exception {
		try {
			checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");
			
			if(isModuloCoordenadorPrograma()) {
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
				obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
			} else if(isModuloProReitor()) {
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				relPessoa.setId(getUsuarioLogado().getProReitor().getId());
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
				obj.setProgramaInstituicaoEnsino(null);
			}
			
			if(!validate())
				return null;				
			
			processador.reEnviar(obj);
			
			if(obj.getTipo().isMudancaNomePrograma())
				addMensagemInformacao("A solicitação de mudança de nome do programa foi enviada com sucesso.");
			else if(obj.getTipo().isMudancaNomeCurso())
				addMensagemInformacao("A solicitação de mudança de nome do curso foi enviada com sucesso.");
			else if(obj.getTipo().isMudancaDataCurso())
				addMensagemInformacao("A solicitação de mudança de data de ínicio do Curso foi enviada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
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
	public void anexarArquivoSolicitacaoAlteracao() throws Exception {
		arquivoSolicitacaoAlteracao = anexarArquivo(anexoSolicitacaoAlteracao);
		
		if (isExisteArquivoSolicitacao()) {
			SolicitacaoDocumento solicitacaoDocumento = new SolicitacaoDocumento();
			solicitacaoDocumento.setArquivo(arquivoSolicitacaoAlteracao);
			solicitacaoDocumento.setSolicitacao(obj);
			solicitacaoDocumento.setTipoDocumento(new TipoDocumento(TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO));
			obj.getDocumentos().add(solicitacaoDocumento);
		}
	}
	
	/**
	 * Responsável por remover um arquivo anexado
	 */
	public void removerAnexoSolicitacaoAlteracao(){
		for (int i=0; obj.getDocumentos().size() > i; i++) {
			SolicitacaoDocumento sd = obj.getDocumentos().get(i);
			if ((sd.getArquivo().getNome() == arquivoSolicitacaoAlteracao.getNome()) && sd.getArquivo().getTamanho() == arquivoSolicitacaoAlteracao.getTamanho()) {
				obj.getDocumentos().remove(i);
				arquivoSolicitacaoAlteracao = null;
				break;
			}
		}
	}
	
	
	/**
	 * Verifica se existe algum curso selecionado
	 * 
	 * @return
	 */
	public boolean existeCursoSelecionado() {
		Boolean temCursoSelecionado = false;
		for(Curso c: obj.getPrograma().getCursos()) {
			if(c.isSelecionado()) {
				temCursoSelecionado = true;
			}
		}
		return temCursoSelecionado;
	}
	
	/**
	 * Indica quando é possível enviar uma solicitação de alteração de curso/programa
	 * 
	 * @return
	 */
	public boolean isPermiteEnviar(){
		if(consultador.isView())
			return false;
		else if(isAlterar() && obj.isBotaoRetornado()){
			return true;
		}
		else if(!isAlterar() && obj.getStatus() == null)
			return true;
		else
			return false;
	}
	
	public boolean isMudancaNomePrograma(){
		if(obj.getTipo().isMudancaNomePrograma())
			return true;
		else
			return false;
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
	 * Retorna a Instituição de Ensino
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String getInstituicaoEnsino() throws DAOException{
		return getUsuarioLogado().getProgramaIes().getInstituicaoEnsino().getNomeSigla();
	}
	
	/**
	 * Retorna a descrição do link localizado abaixo do comprovante de solicitação
	 * 
	 * @return
	 */
	public String getDescricaoLink() {
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA))
			return "Portal do Coordenador";
		else
			return "";
	}
	
	public UploadedFile getAnexoSolicitacaoAlteracao() {
		return anexoSolicitacaoAlteracao;
	}

	public void setAnexoSolicitacaoAlteracao(UploadedFile anexoSolicitacaoAlteracao) {
		this.anexoSolicitacaoAlteracao = anexoSolicitacaoAlteracao;
	}

	public Arquivo getArquivoSolicitacaoAlteracao() {
		return arquivoSolicitacaoAlteracao;
	}

	public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {
		this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;
	}

	public Arquivo getArquivoPortariaCNE() {
		return arquivoPortariaCNE;
	}

	public void setArquivoPortariaCNE(Arquivo arquivoPortariaCNE) {
		this.arquivoPortariaCNE = arquivoPortariaCNE;
	}
	
	public boolean isExisteArquivoSolicitacao() {
		return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
	}
	
	public boolean isExisteArquivoPortariaCNE() {
		return ValidatorUtil.isNotEmpty(arquivoPortariaCNE);
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
}
