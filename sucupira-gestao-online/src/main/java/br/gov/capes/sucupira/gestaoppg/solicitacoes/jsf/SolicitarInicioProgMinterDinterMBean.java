package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.SolicitacaoAlteracaoDataMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoDataMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorMudancaDataMinterDinter;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Controla as solicitações da alteração de datas de início e fim de programa minter/dinter
 * @author Rafael Amorim
 *
 */

@Named
@SessionScoped
public class SolicitarInicioProgMinterDinterMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{

	private final static String SOLICITACAO_INICIO = "/portais/coord_programa/inicio_minter_dinter/formSolicitacao";
	
	private final static String SOLICITACAO_FIM = "/portais/coord_programa/fim_minter_dinter/formSolicitacao";
	
	private final static String COMPROVANTE_INICIO = "/portais/coord_programa/inicio_minter_dinter/comprovanteSolicitacao";
	
	private final static String COMPROVANTE_FIM = "/portais/coord_programa/fim_minter_dinter/comprovanteSolicitacao";
	
	private final static String TRANSACAO_INICIO = "minterDinter_inicioFuncionamento_solicitar";
	
	private final static String TRANSACAO_FIM = "minterDinter_alteracaoFimProjeto_solicitar";
	
	private final static int MESES_MINTER = 24;
	
	private final static int MESES_DINTER = 48;
	
	private final static int MAX_FILE_SIZE = 10485760; //10MB
	
	/** Representa a validação de CPF/Senha*/
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	@Inject
	private SolicitacaoAlteracaoDataMinterDinterDao solicitacaoDataMinterDinter;
	
	/** Responsável pelas validações de regra de negócio referentes ao início de um programa minter/dinter */
	@EJB
	private ProcessadorMudancaDataMinterDinter processador;
	
	/** Representa a consulta geral de solicitações feitas pelo coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	 /** Indica o programa e instituição de ensino do coordenador logado */
	private ProgramaInstituicaoEnsino programaIes;
	
	/** Lista com os programas minter/dinter do programa */
	private List<ProgramaMinterDinter> programas;
	
	/** Representa uma coleção de visualização de programas minter/dinter */
	private Collection<ProgramaMinterDinter> programasVisualizacao;
	
	/** Indica a visualização */
	private boolean visualizar;
	
	/** Indica se a operação é da data de início */
	private boolean inicio;
	
	/** Indica o arquivo anexado no momento da Solicitação de Alteração */
	private UploadedFile anexoSolicitacaoAlteracao;
	
	private Arquivo arquivoSolicitacaoAlteracao;
	
	 public void reset(){
		obj = new SolicitacaoCoordenador();
		obj.setSolicitacaoAlteracaoMinterDinter(new ArrayList<SolicitacaoAlteracaoDataMinterDinter>());
		programaIes = new ProgramaInstituicaoEnsino();
		anexoSolicitacaoAlteracao = null;
		arquivoSolicitacaoAlteracao = null;
	 }
	 
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO_INICIO, TRANSACAO_FIM);
		
		reset();
		
		inicio = getParameterBoolean("inicio");
		
		ProgramaInstituicaoEnsino progIesAtual = null;
		if(isModuloCoordenadorPrograma()) {			
			progIesAtual = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();
		} else {
			progIesAtual = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();			
		}		
		
		programaIes = progIesAtual;		
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.setRenderedIes(false);
		consultador.setCheckIes(true);
		if(isModuloCoordenadorPrograma()) { 
			consultador.setIes(getUsuarioLogado().getCoordenador().getProgramaIes().getInstituicaoEnsino());
		} else if(isModuloProReitor()) {
			consultador.setIes(getUsuarioLogado().getProReitor().getIesAtual());
			consultador.setCheckIes(true);
		}
		
		consultador.setRenderedPrograma(false);
		consultador.setCheckPrograma(true);
		if(isModuloCoordenadorPrograma()) {
			consultador.setPrograma((Programa) getUsuarioLogado().getCoordenador().getPrograma());
		} else if(isModuloProReitor()) {
			consultador.setCheckPrograma(false);
		}
		
		consultador.setCheckTipo(true);
		if (inicio) {
			consultador.setTipo(TipoSolicitacao.INICIO_MINTER_DINTER);
			consultador.setDisabledTipo(false);
			consultador.setRenderedTipoSolicitacao(false);
			consultador.setRenderedModalidade(false);
			consultador.setListaStatus(Arrays.asList(
					new StatusSolicitacao(StatusSolicitacao.ENVIADA),
					new StatusSolicitacao(StatusSolicitacao.RETORNADA),
					new StatusSolicitacao(StatusSolicitacao.RECUSADA),
					new StatusSolicitacao(StatusSolicitacao.AUTORIZADA),
					new StatusSolicitacao(StatusSolicitacao.CANCELADA),
					new StatusSolicitacao(StatusSolicitacao.HOMOLOGADA)));
		} else
			consultador.setTipo(TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES);

		return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_INICIO, TRANSACAO_FIM);
		
		iniciarOperacao();
		
		if(obj.getTipo().getId() == TipoSolicitacao.INICIO_MINTER_DINTER)
			inicio = true;
		else if (obj.getTipo().getId() == TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES ||obj.getTipo().getId() == TipoSolicitacao.FIM_MINTER_DINTER)
			inicio = false;
		else {
			addMensagemErro("Não foi possível identificar a solicitação selecionada. Por favor, tente novamente.");
			return null;
		}
		
		ProgramaInstituicaoEnsino progIesAtual = null;
		if(isModuloCoordenadorPrograma()) {			
			progIesAtual = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();
		} else {
			progIesAtual = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();			
		}
		
		programaIes = progIesAtual;
		
		Collection<SolicitacaoAlteracaoDataMinterDinter> solicitacoes = solicitacaoDataMinterDinter.findMinterDinterBySolicitacao(obj.getId());
		
		obj.setSolicitacaoAlteracaoMinterDinter(solicitacoes);
		obj.setPrograma(obj.getSolicitacaoAlteracaoMinterDinter().iterator().next().getMinterDinter().getPrograma());
		
		programas = new ArrayList<ProgramaMinterDinter>();
		
		for (SolicitacaoAlteracaoDataMinterDinter sol : solicitacoes){
			sol.getMinterDinter().setSelecionado(true);
			programas.add(sol.getMinterDinter());
		}
		
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		Map<Long, Date> dataProg = new HashMap<Long, Date>();
		
		for (SolicitacaoAlteracaoDataMinterDinter sol : obj.getSolicitacaoAlteracaoMinterDinter()) {
			if (inicio)
				dataProg.put(sol.getMinterDinter().getId(), sol.getDataInicioNova());
			else
				dataProg.put(sol.getMinterDinter().getId(), sol.getDataFimNova());
		}
		
		for (ProgramaMinterDinter p : programas) {
			if (!inicio) {
				p.setNovaDataInicio(dataProg.get(p.getId()));
			}
			p.setNovaDataFim(dataProg.get(p.getId()));
			p.setTipoPrograma(p.getTipoPrograma());
			p.setSelecionado(true);
		}
		
		carregarDocumentos();
		
		if (inicio)
			return redirect(SOLICITACAO_INICIO);
		else
			return redirect(SOLICITACAO_FIM);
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
				}
			} catch (Exception e) {
				throw new ArqException(e);
			}
		}
	}
	
	/**
	 * Responsável por inicializar a solicitação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarSolicitacaoInicio() throws DAOException{
		checkTransacao(TRANSACAO_INICIO);

		iniciarOperacao();
		reset();
		consultador.reset();
		
		inicio = true;
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.INICIO_MINTER_DINTER)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de início de funcionamento de Programa Minter/Dinter.");
			return null;
		}	
		 
		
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
		
		// Se for de inicio, deve buscar apenas os que nao tem inicio
		// Se for de fim, deve buscar apenas os que tem inicio
		programas = getDao(ProgramaMinterDinterDao.class).findByProgramaSemDataSolicitada(progIesAtual.getPrograma().getId(), false);
		if (ValidatorUtil.isEmpty(programas)){
			addMensagemErro("Não há nenhum programa Minter/Dinter disponível para esta operação.");
			return null;
		}
		
		addMensagemAviso("Será atribuída automaticamente pelo sistema uma data-fim para o Projeto. Em se tratando de projetos Minter o sistema contará 24 meses após a data de início, em casos de Dinter serão 48 meses. " +
							 "Esta data-fim poderá ser alterada após a homologação do início de funcionamento do projeto através do Portal do Coordenador em Solicitações > Fim de Funcionamento de Minter/Dinter");
		
		programaIes = progIesAtual;
		
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		return SOLICITACAO_INICIO;
		
	}
	
	public String iniciarSolicitacaoFim() throws DAOException{
		checkTransacao(TRANSACAO_FIM);
		
		iniciarOperacao();
		reset();
		consultador.reset();
		
		inicio = false;
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.FIM_MINTER_DINTER)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de fim de funcionamento de Projetos de cooperação entre instituições .");
			return null;
		}	
		 
		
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
		
		// Se for de inicio, deve buscar apenas os que nao tem inicio
		// Se for de fim, deve buscar apenas os que tem inicio
		programas = getDao(ProgramaMinterDinterDao.class).findByProgramaSolicitacaoFim(progIesAtual.getPrograma().getId(), true);
		
		if (ValidatorUtil.isEmpty(programas)){
			addMensagemErro("Não há nenhum programa Minter/Dinter disponível para esta operação.");
			return null;
		}
		
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		programaIes = progIesAtual;
		
		return SOLICITACAO_FIM;
		
	}
	
	/**
	 * Responsável por cadastrar a solicitação
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws NegocioException
	 * @throws ArqException
	 */
	public String cadastrar() throws NegocioException, DAOException,ArqException, Exception{
	
		checkTransacao(TRANSACAO_INICIO, TRANSACAO_FIM);
		
		if(isModuloCoordenadorPrograma()) {
			obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getCoordenador().getRelacionamento()));
			obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes());
		} 
		
		if(!validate()){				
			return null;				
		}
		
		if (getProgramasSelecionados() != null){
			for (ProgramaMinterDinter p : getProgramasSelecionados()){
				SolicitacaoAlteracaoDataMinterDinter sol = new SolicitacaoAlteracaoDataMinterDinter();
				sol.setSolicitacao(obj);
				sol.setMinterDinter(getGenericDao().findByPrimaryKey(p));
				sol.setDataInicioNova(p.getNovaDataInicio());
				
				if (inicio){
					Calendar c = Calendar.getInstance();
					c.setTime(p.getNovaDataInicio());
					c.add(Calendar.MONTH, p.getTipoPrograma().getId() == TipoMinterDinter.MINTER || p.getTipoPrograma().getId() == TipoMinterDinter.MINTER_INTERNACIONAL ? MESES_MINTER : MESES_DINTER );
					p.setNovaDataFim(c.getTime());
				}
				
				sol.setDataFimNova(p.getNovaDataFim());
				obj.getSolicitacaoAlteracaoMinterDinter().add(sol);
			}
		}
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		obj.setPrograma(programaIes.getPrograma());
		
		processador.solicitar(obj);
		
		if (inicio)
			addMensagemInformacao("A solicitação de cadastro de início de programa minter/dinter foi enviada com sucesso.");
		else
			addMensagemInformacao("A solicitação de cadastro de fim de Projeto de Cooperação entre instituições foi enviada com sucesso.");

		return gerarComprovante();
	}
	
	/**
	 * Responsável por reenviar uma solicitação retornada
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String reEnviar() throws NegocioException, DAOException, Exception{
		try {
			checkTransacao(TRANSACAO_INICIO, TRANSACAO_FIM);
			
			if(isModuloCoordenadorPrograma()) {
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getCoordenador().getRelacionamento()));
				obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes());
			} else if(isModuloProReitor()) {
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				relPessoa.setId(getUsuarioLogado().getProReitor().getId());
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
				obj.setProgramaInstituicaoEnsino(null);
			}
			
			if(!validate()){				
				return null;				
			}			 
			
			if (getProgramasSelecionados() != null){
				for (ProgramaMinterDinter p : getProgramasSelecionados()){
					for(SolicitacaoAlteracaoDataMinterDinter sol: obj.getSolicitacaoAlteracaoMinterDinter()){
						if(p.getId() == sol.getMinterDinter().getId()){
							if (inicio){
								sol.setDataInicioNova(p.getNovaDataInicio());
								Calendar c = Calendar.getInstance();
								c.setTime(p.getNovaDataInicio());
								c.add(Calendar.MONTH, p.getTipoPrograma().getId() == TipoMinterDinter.MINTER || p.getTipoPrograma().getId() == TipoMinterDinter.MINTER_INTERNACIONAL ? MESES_MINTER : MESES_DINTER );
								p.setNovaDataFim(c.getTime());
							}
						}
							sol.setDataFimNova(p.getNovaDataFim());
					}
				}
			}
			
			obj.setPrograma(programaIes.getPrograma());
			
			List<SolicitacaoAlteracaoDataMinterDinter> removidas = new ArrayList<SolicitacaoAlteracaoDataMinterDinter>();
			for(SolicitacaoAlteracaoDataMinterDinter sol: obj.getSolicitacaoAlteracaoMinterDinter()){
				boolean rem = true;
				for (ProgramaMinterDinter p : getProgramasSelecionados()){
					if (p.getId() == sol.getMinterDinter().getId())
						rem = false;
				}
				if (rem)
					removidas.add(sol);
			}
			
			processador.removerSolicitacoes(removidas);
			
			processador.reEnviar(obj);
			
			if (inicio)
				addMensagemInformacao("A solicitação de cadastro de início de programa minter/dinter foi enviada com sucesso.");
			else
				addMensagemInformacao("A solicitação de cadastro de fim de programa Projeto de Cooperação entre Instituições foi enviada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		} catch (ArqException e) {
			e.printStackTrace();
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
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(getProgramasSelecionados())) {
			lista.addErro("É necessário selecionar no mínimo um programa minter e/ou dinter.");
		} else {
			for (ProgramaMinterDinter p : getProgramasSelecionados()) {
				if(inicio){
					if (ValidatorUtil.isEmpty(p.getNovaDataInicio()))
						lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data de Início de Funcionamento");
					else
						ValidatorUtil.validateCampoDate(p.getNovaDataInicio(), "Data de Início", lista);

				} else {
					if (ValidatorUtil.isEmpty(p.getNovaDataFim()))
						lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data de Fim de Funcionamento");
					else {
						ValidatorUtil.validateCampoDate(p.getNovaDataFim(), "Data de Fim", lista);
						ValidatorUtil.validaOrdemTemporalDatas(p.getInicio(), p.getNovaDataFim(), false, "Data de Fim de Funcionamento", lista);
					}
				}

				if (!lista.isEmpty())
					break;
			}
		}
		
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", lista);
//		ValidatorUtil.validateRequired(arquivoSolicitacaoAlteracao, "Convênio assinado", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", lista);

		ValidatorUtil.validateRequired(obj.getDocumentos(), "Anexo da Solicitação", lista);

		confirm.validate(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por gerar o comprovante da solicitação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private String gerarComprovante() throws DAOException{
		
		if (inicio)
			return COMPROVANTE_INICIO;
		else
			return COMPROVANTE_FIM;
	}
	
	public List<ProgramaMinterDinter> getProgramasSelecionados(){
		
		List<ProgramaMinterDinter> selecionados = new ArrayList<ProgramaMinterDinter>();
		for (ProgramaMinterDinter prog : programas){
			if (prog.isSelecionado())
				selecionados.add(prog);
		}
		
		return selecionados;
		
	}
	
	/**
	 * Indica quando é possível enviar uma solicitação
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
	
	public boolean isExisteArquivoSolicitacao() {
		return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
	}

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}
	
	public String getInstituicaoEnsino(){
		return programaIes.getInstituicaoEnsino().getNomeSigla();
	}
	
	public String getPrograma(){
		return programaIes.getPrograma().getDescricao();
	}

	public List<ProgramaMinterDinter> getProgramas() {
		return programas;
	}

	public void setProgramas(List<ProgramaMinterDinter> programas) {
		this.programas = programas;
	}

	public Collection<ProgramaMinterDinter> getProgramasVisualizacao() {
		return programasVisualizacao;
	}

	public void setProgramasVisualizacao(
			Collection<ProgramaMinterDinter> programasVisualizacao) {
		this.programasVisualizacao = programasVisualizacao;
	}

	public boolean isVisualizar() {
		return visualizar;
	}

	public void setVisualizar(boolean visualizar) {
		this.visualizar = visualizar;
	}

	public boolean isInicio() {
		return inicio;
	}

	public void setInicio(boolean inicio) {
		this.inicio = inicio;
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

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}	
	
	
	

}
