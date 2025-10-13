package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.TreeSet;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.Transient;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.HistoricoProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.NaturezaFinanciamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.SituacaoProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.HistoricoProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaFinanciamento;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProjetoPesquisa;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por realizar as operações que envolvem os projetos de pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ProjetoPesquisaMBean extends ColetaOnlineMBean<ProjetoPesquisa>{

	public final static String CADASTRAR = "/coleta_online/projetoPesquisa/formProjetoPesquisa";

	public final static String TRANSACAO = "coletaOnline.projetoPesquisa.gerenciar";
	
	/** Representa as validações de regra referentes ao projeto de pesquisa */
	@EJB
	private ProcessadorProjetoPesquisa processador;
	
	/** MBean responsável por cuidar da listagem de projeto de pesquisas */
	@Inject
	private ListagemProjetoPesquisaMBean executorListagem;

	/** Indica a associção da linha com o projeto para ser adicionada ao mesmo */
	private ProjetoLinhaPesquisa projetoLinhaPesquisa;
	
	/** Indica um membro de projeto. */
	private MembroProjeto membro;
	
	/** Indica um financiador do projeto. */
	private FinanciadorProjeto financiador;

	/** Indica a alteração de financiador */
	private boolean alterarFinanciador;
	
	/** Indica se no autocomplete será trazido pessoas inativas */
	private boolean trazerInativos;
	
	private HistoricoProjetoPesquisa historicoSituacao;
	
	private boolean isProgramaAtivo;
	
	/** Representa a situação do discente em um determinado contexto */
	@Transient
	private DiscenteSituacao situacao = new DiscenteSituacao();
	/**
	 * Construtor padrão
	 */
	public ProjetoPesquisaMBean(){
		resetDadosCadastro();
	}

	/**
	 * Inicializa os objetos.
	 */
	private void resetDadosCadastro(){
		obj = new ProjetoPesquisa();
		obj.setSituacaoProjeto(new SituacaoProjeto());
		obj.setHistorico(new ArrayList<HistoricoProjetoPesquisa>());
		obj.setHistoricoLinha(new TreeSet<ProjetoLinhaPesquisa>());
		
		historicoSituacao = new HistoricoProjetoPesquisa();
		
		membro = new MembroProjeto();
		
		resetFinanciador();
		
		resetProjetoLinhaPesquisa();
		
		trazerInativos = false;
	}
	
	/**
	 * Responsável por inicializar os dados do financiador
	 */
	private void resetFinanciador(){
		alterarFinanciador = false;
		financiador = new FinanciadorProjeto();
		financiador.inicializaDados();
	}
	
	/**
	 * Inicializa os dados do Projeto Linha Pesquisa
	 */
	private void resetProjetoLinhaPesquisa(){
		projetoLinhaPesquisa = new ProjetoLinhaPesquisa();
		projetoLinhaPesquisa.setLinhaPesquisa(new LinhaPesquisa());
	}

	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String entrarManutencaoProjetoPesquisa() throws DAOException {
		checkTransacao(TRANSACAO);
		resetDadosCadastro();
		setIsProgramaAtivo();
		return executorListagem.entrarListagem();
	}

	/**
	 * Responsável por iniciar o cadastro de um projeto de pesquisa
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		resetDadosCadastro();
		
		if(getProgramaAtual().getSituacaoPrograma().getTipoSituacao().isEmDesativacao()){
			addMensagemErro("Não é possível cadastrar um projeto de pesquisa para um programa com situação em desativação.");
			return null;
		}
		
		return redirect(CADASTRAR);
	}

	/**
	 * Responsável por validar a inserção de um  membro ao projeto
	 * @param e
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	private boolean validateAddMembro(AjaxBehaviorEvent e) throws DAOException, NegocioException {
		
		ListaMensagemNegocio erros = processador.validaAddMembro(membro, obj);
		
		ListaMensagens lista = getMensagensErro(erros);
	
		if(!lista.isEmpty())
			addMensagensAjax(lista, e.getComponent().getClientId());

		return lista.isEmpty();
	}

	/**
	 * Responsável por adicionar um membro ao projeto
	 * 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void addMembro(AjaxBehaviorEvent e) throws DAOException, NegocioException{
		
		membro.setPrograma(getProgramaAtual());
		PessoaCategoriaProgramaHelper.fillPessoaCategoriaPrograma(membro);
		
		if(validateAddMembro(e)){
			membro.setProjeto(obj);
			membro.setResponsavelProjeto(false);
			membro.setPrograma(getProgramaAtual());

			obj.getMembros().add(membro);

			atualizarOrdemMembros();

			membro = new MembroProjeto();
		}
	}

	/**
	 * Responsável por remover um membro do projeto
	 * 
	 * @throws DAOException
	 */
	public void removerMembro(AjaxBehaviorEvent e) throws DAOException{
		long idRelacionamento = getParameterLong("idRelacionamento");
		long index = getParameterInt("index");
		
		if(isEmpty(obj.getMembrosRemovidos()))
			obj.setMembrosRemovidos(new ArrayList<MembroProjeto>());
		
		if(idRelacionamento > 0){
			for(int i = 0; i < obj.getMembros().size(); i++){
				if(i == index && obj.getMembros().get(i).getRelacionamento().getId() == idRelacionamento){
					MembroProjeto removido = obj.getMembros().remove(i);
					if(removido.getId() > 0)
						obj.getMembrosRemovidos().add(removido);
					break;
				}
			}
		}
		
		atualizarOrdemMembros();
	}

	/**
	 * Atualiza o index dos membros de projeto
	 */
	private void atualizarOrdemMembros(){
		if(!obj.getMembros().isEmpty()){
			Collections.sort((List<MembroProjeto>)obj.getMembros(), new Comparator<MembroProjeto>() {
				@Override
				public int compare(MembroProjeto m1, MembroProjeto m2) {
					return (m1.getPessoa().getNmPessoa().compareTo(m2.getPessoa().getNmPessoa()));
				}
			});
		}
	}
	
	/**
	 * Responsável por adicionar um financiador ao projeto
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void addFinanciador(AjaxBehaviorEvent e) throws DAOException, NegocioException{
		
		if(!validateAddFinanciador(e))
			return ;
		
		//Se já tiver cadastrado, apenas é substituido
		if(financiador.getId() > 0){
			obj.getFinanciadores().set(obj.getFinanciadores().indexOf(financiador), financiador);
		
		}else {
			//Se é alteração, então substitui pela referência
			boolean existe = false;
			for(FinanciadorProjeto f : obj.getFinanciadores()){
				if(f.getNatureza().equals(financiador.getNatureza()) && f.getProgramaFinanciador().equals(financiador.getProgramaFinanciador())){
					f = financiador;
					existe = true;
					break;
				}
			}
			
			//Caso não existe, então adiciona
			if(!existe){
				financiador.setNatureza(getGenericDao().findByPrimaryKey(financiador.getNatureza()));
				financiador.setProgramaFinanciador(getGenericDao().findByPrimaryKey(financiador.getProgramaFinanciador()));
				financiador.setProjeto(obj);
				financiador.setPrograma(getProgramaAtual());
				
				obj.getFinanciadores().add(financiador);
			}
		}
		
		resetFinanciador();
	}

	/**
	 * Valida a adição de um financiador ao projeto
	 * @return
	 * @throws NegocioException 
	 */
	private boolean validateAddFinanciador(AjaxBehaviorEvent e) throws NegocioException {
		
		ListaMensagemNegocio erros = processador.validaAddFinanciador(financiador, obj);
		
		ListaMensagens lista = getMensagensErro(erros);

		if(!lista.isEmpty())
			addMensagensAjax(lista, e.getComponent().getClientId());

		return lista.isEmpty();
	}

	private ListaMensagens getMensagensErro(ListaMensagemNegocio erros) {
		ListaMensagens lista = new ListaMensagens();
		lista.addAllErro(erros.getMensagens());
		return lista;
	}

	/**
	 * Responsável por remover um financiador do projeto
	 * 
	 * @throws DAOException
	 */
	public void removerFinanciador(AjaxBehaviorEvent e) throws DAOException{
		
		long idNatureza = getParameterLong("id_natureza");
		long idProgramaFinanciador = getParameterLong("id_programa_financiador");
		
		if(ValidatorUtil.isEmpty(obj.getFinanciadoresRemovidos()))
			obj.setFinanciadoresRemovidos(new ArrayList<FinanciadorProjeto>());
		
		int i = 0;
		for (FinanciadorProjeto f : obj.getFinanciadores()){
			if(f.getNatureza().getId() == idNatureza && f.getProgramaFinanciador().getId() == idProgramaFinanciador){
				if(f.getId() > 0)
					obj.getFinanciadoresRemovidos().add(f);
				obj.getFinanciadores().remove(i);
				break;
			}
			i++;
		}
		
		resetFinanciador();
	}
	
	/**
	 * Indica a descrição do botão de adicionar/alterar financiador
	 * 
	 * @return
	 */
	public String getDescricaoBotaoAlterar(){
		return alterarFinanciador ? "Alterar Financiador" : "Adicionar Financiador";
	}
	
	/**
	 * Responsável por iniciar a alteração do financiador
	 * 
	 * @param f
	 */
	public void preAlterarFinanciador(AjaxBehaviorEvent e){
		resetFinanciador();

		alterarFinanciador = true;
		
		long idNatureza = getParameterLong("id_natureza");
		long idProgramaFinanciador = getParameterLong("id_programa_financiador");
		
		for (FinanciadorProjeto f : obj.getFinanciadores()){
			if(f.getNatureza().getId() == idNatureza && f.getProgramaFinanciador().getId() == idProgramaFinanciador){
				financiador = f;
				break;
			}
		}
	}
	
	/**
	 * Responsável por cadastrar um projeto de pesquisa
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String cadastrar() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO);
		
		validaDadosObrigatorios();

		boolean alteracao = isAlterar();

		obj.setPrograma(getProgramaAtual());
        obj.setNome(obj.getNome().trim());
		
		if(!alteracao && ValidatorUtil.isEmpty(obj.getHistorico())){
			historicoSituacao.setSituacao(getGenericDao().findByPrimaryKey(SituacaoProjeto.class, SituacaoProjeto.EM_ANDAMENTO));
			obj.getHistorico().add(historicoSituacao);
		}
		
		processador.cadastrar(obj);
		
		addMensagemInformacao(alteracao ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Projeto de Pesquisa");
		
		resetFinanciador();
		
		finalizarOperacao();	


		executorListagem.setAno(CalendarUtil.getAnoAtual());
		return executorListagem.consultar();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public void validaDadosObrigatorios() throws NegocioException{
		processador.validaDadosObrigatorios(obj, isAlterar(), getProgramaAtual());
	}

	/**
	 * Responsável por visualizar os dados de um projeto de pesquisa.
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ContentNotFoundException 
	 */
	public void visualizar() throws DAOException{
		long idProjeto = getParameterLong("idProjeto");
		int anoView = executorListagem.getAno();
		
		getGenericDao().checkExitencia(ProjetoPesquisa.class, idProjeto);
		objView = getGenericDao().findByPrimaryKey(ProjetoPesquisa.class, idProjeto);
		
		HistoricoProjetoPesquisa inicial = getDao(HistoricoProjetoPesquisaDao.class).findSituacaoInicial(objView.getId());
		if(inicial != null){
			objView.setDataInicio(inicial.getDataSituacao());
		}
		
		objView.setMembros(getDao(MembroProjetoDao.class).findMembros(objView.getId(), anoView));
		objView.setFinanciadores(getDao(FinanciadorProjetoDao.class).findByProjeto(objView.getId()));
		
		objView.setHistorico(getDao(HistoricoProjetoPesquisaDao.class).findHistorico(objView.getId()));
		objView.setHistoricoLinha(getDao(ProjetoLinhaPesquisaDao.class).findByProjetoPesquisa(objView.getId()));
		objView.setProducoesAssociadas(getDao(ProducaoDao.class).findByProjetoPesquisa(objView.getId()));
		objView.setTrabalhosConclusao(getDao(TrabalhoConclusaoDao.class).findByLinhaEProjetoPesquisa(0, objView.getId()));
		objView.getPrograma().setRede(getDao(ProgramaDao.class).isProgramaEmAssociacao(objView.getPrograma().getId()));
	}
	
	/**
	 * Responsável por recuperar um projeto de pesquisa que será alterado
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preAlterar() throws Exception{
		checkTransacao(TRANSACAO);

		iniciarOperacao();
		
		long idProjetoPesquisa = getParameterLong("id_projeto");
		
		if(isAlteracaoColeta()){
			idProjetoPesquisa = getIdObj();
			setAlteracaoColeta(false);
			executorListagem.resetFiltros();
		}
		
		obj = getGenericDao().findByPrimaryKey(ProjetoPesquisa.class, idProjetoPesquisa);			
		
		obj.setHistoricoLinha(getDao(ProjetoLinhaPesquisaDao.class).findByProjetoPesquisa(obj.getId()));
		obj.setHistorico(getDao(HistoricoProjetoPesquisaDao.class).findHistorico(obj.getId()));
		obj.setDataInicio(obj.getHistorico().get(0).getDataSituacao());
		
		obj.setMembros(getDao(MembroProjetoDao.class).findMembros(obj.getId(), 0));
		obj.setFinanciadores(getDao(FinanciadorProjetoDao.class).findByProjeto(obj.getId()));
		
		membro = new MembroProjeto();
		trazerInativos = false;
		historicoSituacao = new HistoricoProjetoPesquisa();
		resetFinanciador();
		resetProjetoLinhaPesquisa();

		return redirect(CADASTRAR);
	}

	/**
	 * Método responsável por retornar todos os proejtos de pesquisa
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> getAllProjetos() throws ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(ProjetoPesquisaDao.class).findByPrograma(getProgramaAtual().getId(), obj.getId()), "id", "nome");
	}

	/**
	 * Método responsável por retornar o texto de gerênciamento de referências para o coordenador
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String getTextoDescritivoReferencias() throws DAOException{
		return "Caro(a) Coordenador(a), <br/><br/>" +
				"<p> O gerenciamento de referências é uma funcionalidade que apresenta as referências " +
				"associadas ao Projeto de Pesquisa selecionado e permite, desta forma, que tais referências " +
				"(Produções Intelectuais e Trabalhos de Conclusão) possam ser realocadas para outros " +
				"Projetos de Pesquisa, possibilitando o gerenciamento entre elas e a integridade das informações. " +
				"Para que seja possível gerenciar os Projetos de Pesquisa, o sistema apresenta como opções " +
				"os demais Projetos de Pesquisa vinculados ao programa. </p>";
	}

	/**
	 * Responsável por remover um projeto de pesquisa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String remover() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);

		long idProjeto = getParameterLong("id_projeto");

		ProjetoPesquisa projeto = getGenericDao().findByPrimaryKey(ProjetoPesquisa.class, idProjeto);

		if(projeto != null){
			processador.remover(projeto);
		}

		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Projeto de Pesquisa");

		return executorListagem.consultar();
	}

	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String voltarListagem() throws DAOException{
		finalizarOperacao();
		return executorListagem.consultar();
	}
	
	/**
	 * Autocomplete dos membros de projeto
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteMembros(String nome) throws Exception{
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens = pessoasByCategoria(	nome, 
									membro.getCategoria().getId(), 
									CalendarUtil.getAnoAtual(), 
									null, 
									getProgramaAtual().getId(), 
									trazerInativos);
		return itens;
	}
	
	/**
	 * Método temporário para popular o autocomplete de membros de projeto
	 */
	public List<SelectItem> pessoasByCategoria(String nome, long idTipoPapelPessoa, int ano, Date dataConsulta, long idPrograma, boolean trazerInativos) throws Exception{
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		List<Discente> discentes = null;
		List<Docente> docentes = null;
		List<ParticipanteProgramaIes> participantes = null;
		List<PosDoc> posdoc = null;
		List<Egresso> egresso = null;		
		
		if(ValidatorUtil.isEmpty(getProgramaAtual()) || ValidatorUtil.isEmpty(getProgramaIesAtual())) {
			return null;
		}
		
		if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_DOCENTE) {
			long idIes = getProgramaAtual().isRede() ? 0 : getProgramaIesAtual().getPrincipal() ? 0 : obj.getInstituicaoEnsino().getId() ;	
				docentes = getDao(DocenteDao.class).findByPessoaProgramaAno(nome, idPrograma, ano, dataConsulta, 0, idIes, trazerInativos);		
		} else if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_DISCENTE){
			Long idIes = getProgramaAtual().isRede() ? null : getProgramaIesAtual().getPrincipal() ? null : obj.getInstituicaoEnsino().getId() ;
			discentes = getDao(DiscenteDao.class).findByPessoaProgramaAnoIes(nome, idPrograma, trazerInativos, ano, dataConsulta, idIes);
		}else if(idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO){
			long idIes = getProgramaAtual().isRede() ? 0 : getProgramaIesAtual().getPrincipal() ? 0 : obj.getInstituicaoEnsino().getId() ;	
			participantes = getDao(ParticipanteExternoDao.class).findByNomeCpfProgramaAno(nome, idPrograma, ano, dataConsulta, idIes, trazerInativos);			
		} else if (idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR) {
			Long idIes = getProgramaAtual().isRede() ? null : getProgramaIesAtual().getPrincipal() ? null : obj.getInstituicaoEnsino().getId() ;
			posdoc = getDao(PosDocDao.class).findByPessoaProgramaAno(ano, null, null, idIes, idPrograma, nome, null, dataConsulta, trazerInativos);
		} else if (idTipoPapelPessoa == TipoPapelPessoa.TIPO_PAPEL_EGRESSO) {
			Long idIes = getProgramaAtual().isRede() ? null : getProgramaIesAtual().getPrincipal() ? null : getProgramaIesAtual().getInstituicaoEnsino().getId();
			egresso = getDao(EgressoDao.class).findGeral(null, nome, null, null, getProgramaAtual().getId(),idIes,true,null, false, true);
			
        }
		
		if(ValidatorUtil.isNotEmpty(docentes)){
			for(Docente d : docentes) {
				SelectItem item = new SelectItem();
				item.setValue(d.getId());
				if (!getProgramaAtual().isRede() || !getProgramaIesAtual().getPrincipal()) {				
					item.setLabel(d.getPessoa().getNmPessoa());
				}else {
					item.setLabel(d.getPessoa().getNmPessoa()+" ("+d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino()+")");
				}
				itens.add(item);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(discentes)){
			for(Discente d : discentes) {
				SelectItem item = new SelectItem();
				item.setValue(d.getId());
				if (!getProgramaAtual().isRede() || !getProgramaIesAtual().getPrincipal()) {					
					item.setLabel(d.getPessoa().getNmPessoa() + " ("+d.getGrauAcademico().getDenominacao()+" - " +d.getSituacaoDiscente()+ ")");
				}else {
					item.setLabel(d.getPessoa().getNmPessoa() +" - "+d.getGrauAcademico().getDenominacao()+" ("+d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getSgInstituicaoEnsino()+ d.getSituacaoDiscente()+")");
				}
				
				itens.add(item);
			}
		}
			
		if(ValidatorUtil.isNotEmpty(participantes)){
			for(ParticipanteProgramaIes p : participantes) {
				SelectItem item = new SelectItem();
				item.setValue(p.getId());
				if (!getProgramaAtual().isRede() || !getProgramaIesAtual().getPrincipal()) {
					item.setLabel(p.getPessoa().getNmPessoa());
				}else {
					item.setLabel(p.getPessoa().getNmPessoa()+" ("+p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino()+")");
				}			
				
				itens.add(item);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(posdoc)){
			for(PosDoc p : posdoc) {
				SelectItem item = new SelectItem();
				item.setValue(p.getId());
				if (!getProgramaAtual().isRede() || !getProgramaIesAtual().getPrincipal()){				
					item.setLabel(p.getPessoa().getNmPessoa());
				}else {
					item.setLabel(p.getPessoa().getNmPessoa()+" ("+p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino()+")");	
				}
				
				itens.add(item);
			}
		}

		if(ValidatorUtil.isNotEmpty(egresso)){
			for(Egresso e : egresso) {
				SelectItem item = new SelectItem();
				item.setValue(e.getId());
				if (!getProgramaAtual().isRede() || !getProgramaIesAtual().getPrincipal()){				
					item.setLabel(e.getPessoa().getNmPessoa());
				}else {
					item.setLabel(e.getPessoa().getNmPessoa()+" ("+e.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino()+")");	
				}
				
				itens.add(item);
			}
		}
		
		
		return itens;
	}
	
	/**
	 * Inicializa o membro do projeto a ser adicionado.
	 * 
	 * @param e
	 */
	public void selecionaCategoria(AjaxBehaviorEvent e){
		membro.getRelacionamento().setId(0);
		membro.setPessoa(new PessoaFisica());
		membro.setIdPessoaCategoriaProgramaSelecionada(0);
		trazerInativos = false;
	}

	/**
	 * Autocomplete dos financiadores de acordo com o programa atual
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getFinanciadoresPrograma() throws Exception{
		return toSelectItens(getDao(ProgramaFinanciadorDao.class).findByPrograma(getProgramaAtual().getId()), "id", "descricaoFinanciadorProgramaFomento");
	}

	/**
	 * Inicializa a quantidade de alunos de especialização
	 * 
	 * @param e
	 */
	public void selecionaAlunoEspecializacao(AjaxBehaviorEvent e){
		obj.setQtdAlunosEspecializacao(0);
	}

	/**
	 * Responsável por recuperar as situação de um projeto de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception{
		
		Collection<SelectItem> situacoes = new ArrayList<SelectItem>();
		
		if(isAlterar()){
			situacoes = toSelectItens(getDao(SituacaoProjetoDao.class).findAllAtivosProjetado(), "id", "nome");
		}else{
			situacoes.add(new SelectItem(SituacaoProjeto.EM_ANDAMENTO, "EM ANDAMENTO"));
		}
		
		return situacoes;
	}
	
	public Collection<SelectItem> getLinhasPesquisaCadastro() throws Exception{
		return toSelectItens(getDao(LinhaPesquisaDao.class).findByPrograma(getProgramaAtual().getId()), "id", "nomeLinhaArea");
	} 

	/**
	 * Responsável por recuperar todas as naturezas de financiamento
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getNaturezasFinanciamento() throws Exception{
		List<SelectItem> itensRestantes = new ArrayList<SelectItem>();
		List<SelectItem> itensBanco = toSelectItens(getDao(NaturezaFinanciamentoDao.class).findAllAtivosProjetado(), "id", "denominacao");		
		for(SelectItem i : itensBanco) {
			if(new Long(i.getValue().toString()) != NaturezaFinanciamento.SEM_AUXILIO ) {
				itensRestantes.add(i);
			}
		}		
		return itensRestantes;
	}
	
	/**
	 * Verifica se o programa é em rede
	 * 
	 * @return
	 */
	public boolean isProgramaRede(){
		return getDadosAcesso().isProgramaRede();
	}
	
	public boolean isMostrarToolTipMembros(){
		return (!trazerInativos && (membro.getCategoria().isDiscente() || membro.getCategoria().isTodos()));
	}

	/**
	 * Valida a adição de uma nova linha de pesquisa ao projeto
	 * @param e
	 * @return
	 * @throws NegocioException 
	 */
	private boolean validateAddLinhaPesquisa(AjaxBehaviorEvent e) throws NegocioException {
		
		ListaMensagemNegocio erros = processador.validaAddLinhaPesquisa(obj, projetoLinhaPesquisa);
		
		ListaMensagens lista = getMensagensErro(erros);
		
		

		if(!lista.isEmpty()){
			addMensagensAjax(lista, e.getComponent().getClientId());
		}

		return lista.isEmpty();
	}
	
	/**
	 * Adiciona uma nova linha ao projeto de pesquisa
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void addLinhaPesquisa(AjaxBehaviorEvent e) throws DAOException, NegocioException {
		
		if(!validateAddLinhaPesquisa(e)){
			return;
		}
		
		projetoLinhaPesquisa.setLinhaPesquisa(getGenericDao().findByPrimaryKey(projetoLinhaPesquisa.getLinhaPesquisa()));
		projetoLinhaPesquisa.setPrograma(getProgramaAtual());
		projetoLinhaPesquisa.setProjetoPesquisa(obj);

		if (ValidatorUtil.isEmpty(obj.getHistoricoLinha()))
			obj.setHistoricoLinha(new ArrayList<ProjetoLinhaPesquisa>());
			
		obj.getHistoricoLinha().add(projetoLinhaPesquisa);
		
		resetProjetoLinhaPesquisa();
	}
	
	/**
	 * Remove uma linha de pesquisa do projeto
	 * @param projetoLinhaPesquisa
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void removerLinhaPesquisa(ProjetoLinhaPesquisa projetoLinhaPesquisa) {
		
		ListaMensagemNegocio lista = processador.validaRemocaoLinhaPesquisa(projetoLinhaPesquisa.getLinhaPesquisa().getId(), obj.getId());
		
		if(!lista.isEmpty()) {
			addMensagemErro(lista);
			return;
		}
		
		obj.getHistoricoLinha().remove(projetoLinhaPesquisa);
	}
	
	/**
	 * Responsável por adicionar uma situação nova ao projeto de pesquisa
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void adicionarSituacao(AjaxBehaviorEvent e) throws DAOException, NegocioException {
		
		if(!validateAddSituacao(e))
			return;
		
		//Adiciona
		historicoSituacao.setSituacao(getGenericDao().findByPrimaryKey(historicoSituacao.getSituacao()));
		obj.getHistorico().add(historicoSituacao);
		
		//Limpa formulário		
		historicoSituacao = new HistoricoProjetoPesquisa();
		historicoSituacao.setSituacao(new SituacaoProjeto());
	}
	
	/**
	 * Valida a inserção de uma situação nova no projeto
	 * @return
	 * @throws NegocioException 
	 */
	private boolean validateAddSituacao(AjaxBehaviorEvent e) throws NegocioException {
		processador.validaAddSituacao(historicoSituacao, obj);
		
		return true;
	}

	/**
	 * Remove uma situação do projeto de pesquisa
	 */
	public void removerSituacao(AjaxBehaviorEvent e) {
		if(isEmpty(obj.getHistoricoRemovido())) 
			obj.setHistoricoRemovido(new ArrayList<HistoricoProjetoPesquisa>());
		
		if(ValidatorUtil.isNotEmpty(obj.getHistorico())){
			HistoricoProjetoPesquisa situacaoRemovida = obj.getHistorico().remove(obj.getHistorico().size() - 1);
			if(situacaoRemovida.getId() > 0)
				obj.getHistoricoRemovido().add(situacaoRemovida);
		}
	}
	
	public boolean isProjetoExistente() throws ConfiguracaoAmbienteException {
		boolean isProjetoValido = true;
		try {
			validaDadosObrigatorios();
		} catch (NegocioException e) {
			e.printStackTrace();
			isProjetoValido = false;
		}
			
		if(isProjetoValido && ValidatorUtil.isEmpty(obj)) {
            if (getDao(ProjetoPesquisaDao.class).findQuantitativoProjetoExistente(obj.getNome(), obj.getNatureza().getId(), obj.getDataInicio(), obj.getSituacao().getId(), getProgramaAtual().getId(), obj.getId()) > 0)
                return true;
        }
		
        return false;
	}
	
	public boolean isPermiteRemoverSituacao(int index){		
		return obj.getHistorico().size() > 1 && index == (obj.getHistorico().size() - 1);
	}
	
	public boolean isPermiteAlterarDataSituacao(int index){
		return obj.getHistorico().size() > 1 && index == (obj.getHistorico().size()-1);
	}
	
	public MembroProjeto getMembro() {
		return membro;
	}

	public void setMembro(MembroProjeto membro) {
		this.membro = membro;
	}

	public FinanciadorProjeto getFinanciador() {
		return financiador;
	}

	public void setFinanciador(FinanciadorProjeto financiador) {
		this.financiador = financiador;
	}

	public void setAlterarFinanciador(boolean alterarFinanciador) {
		this.alterarFinanciador = alterarFinanciador;
	}

	public boolean isAlterarFinanciador() {
		return alterarFinanciador;
	}

	public HistoricoProjetoPesquisa getHistoricoSituacao() {
		return historicoSituacao;
	}

	public void setHistoricoSituacao(HistoricoProjetoPesquisa historicoSituacao) {
		this.historicoSituacao = historicoSituacao;
	}

	public boolean isTrazerInativos() {
		return trazerInativos;
	}

	public void setTrazerInativos(boolean trazerInativos) {
		this.trazerInativos = trazerInativos;
	}

	public ProjetoLinhaPesquisa getProjetoLinhaPesquisa() {
		return projetoLinhaPesquisa;
	}

	public void setProjetoLinhaPesquisa(ProjetoLinhaPesquisa projetoLinhaPesquisa) {
		this.projetoLinhaPesquisa = projetoLinhaPesquisa;
	}

	public ListagemProjetoPesquisaMBean getExecutorListagem() {
		return executorListagem;
	}

	public void setExecutorListagem(ListagemProjetoPesquisaMBean executorListagem) {
		this.executorListagem = executorListagem;
	}
	
	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
}