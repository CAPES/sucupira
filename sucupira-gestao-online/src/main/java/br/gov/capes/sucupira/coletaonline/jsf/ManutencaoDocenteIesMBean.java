package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroDocente;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;

/**
 * MBean responsável pela função de realizar a transferência de docente entre IES para programas em rede.
 * 
 * @author César Awawdeh
 *
 */
@Named
@SessionScoped
public class ManutencaoDocenteIesMBean extends AbstractCadastroPessoaMBean<Docente>  {
	 
	
	private static final long serialVersionUID = 6706804937347036642L;

	public final static String LISTAGEM = "/coleta_online/manutencaoDocente/listaDocente";
	public final static String VISUALIZAR_DOCENTE = "/coleta_online/manutencaoDocente/viewDocente";
	public final static String FORM_VINCULO = "/coleta_online/manutencaoDocente/formVinculo";
	public final static String GERENCIAR_REFERENCIAS = "/coleta_online/manutencaoDocente/gerenciarReferencias";
	
	public final static String FORM_DOCENTE_IES_TRANSFERENCIA = "/coleta_online/manutencaoDocente/formDocenteTransferenciaIes";

	private final static String TRANSACAO = "coletaOnline.docentes.gerenciar";
	
	/** Responsável pelas operações de persistência referentes ao cadastro de Docente */
	@EJB
	private ProcessadorCadastroDocente processadorDocente;
	
	/** Variáveis usadas nos filtros */
	private boolean checkDocente, checkCategoria, checkBolsaProdutividade, checkInstituicao, checkMinterDinter;;
	private String nomeDocente, bolsaProdutividade;
	private long idCategoria;

	private List<SelectItem> comboMinterDinter;
    private List<SelectItem> comboIes;
	private List<SelectItem> comboCategoria;
    private InstituicaoEnsino ies;
	
	/** Variáveis usadas como parametro na consulta */
	private ProgramaMinterDinter programaMinterDinter;
	private int ano;
	
	/** Indica se o programa está em rede */
	private boolean programaEmRede;

    private LinkedHashMap<Long, List<Docente>> mapDocentes;
	
	/** Coleção dos docentes retornados da consulta */
	private List<Docente> docentes;
	
	/** Map para visualização da atuação do discente fora do programa */
	private Map<String, Map<String, Map<String, String>>> mapAtuacaoExterna;
	
	/** Representa uma lista de Instituições de Ensino em atuação */
	private List<InstituicaoEnsino> instituicoesEnsinoOutrasAtuacoes;
	
	/** Representa um mapa dos Discentes em atuação no programa */
	private Map<Long, List<Programa>> mapaAtuacaoDiscenteIes;
	
	/** Representa um mapa dos Participantes Externos em atuação no programa */
	private Map<Long, List<Programa>> mapaAtuacaoParticipanteExternoIes;
	
	private List<ProgramaInstituicaoEnsino> programasIes;
	
	/** Variável usada para o ano da pesquisa */
	private int anoReferencias;
	
	/** Variável usada para listar as turmas e seus respectivos níveis de ensino */
	private Map<Long, String> mapaTurmas;
	
	/** Variável usada para listar os trabalhos de conclusão e seus respectiveis tipos de participacao do docente */
	private Map<Long, String> mapaTrabalhosConclusao;
	
	/** Indica se o caso de uso é a consulta geral do docente, pela DAV */
	private boolean consultaGeral;
	
	/** Data da desvinculação do docente */
	private Date dataVinculo;
	
	/** Categoria selecionada para a funcionalidade de vincular */
	private CategoriaDocente categoriaVincular;
	
	/** Indica se a ação é de vincular ou de desvincular */
	private boolean vincular;
	
	private ProgramaInstituicaoEnsino pies;
	
	private Date dataTransferencia;
	
	/** Endereço da pessoa Docente */
	private CorreioEletronico correioEletronico;
	
	/** Título de Pessoa Física */
	private TituloPessoaFisica tituloPessoaFisica;

	private boolean existeHistoricoTransferenciaDocente;
	
	/** Representa o controle de consultas referentes ao vínculo de emprego do Docente */
	@Inject
	private VinculoEmpregoDao vinculoDocenteDao;

	public String isPossuiVinculos() {
		return possuiVinculos;
	}

	public void setPossuiVinculos(String possuiVinculos) {
		this.possuiVinculos = possuiVinculos;
	}

	private String possuiVinculos;


	public Date getDataTransferencia() {
		return dataTransferencia;
	}

	public void setDataTransferencia(Date dataTransferencia) {
		this.dataTransferencia = dataTransferencia;
	}

	@Override
	public String preAlterar() throws Exception {
		checkTransacao(TRANSACAO);
		
		ies = new InstituicaoEnsino();
		dataTransferencia = null;
		
		long idDocente = getParameterLong("id_docente");
		
		getGenericDao().checkExitencia(Docente.class, idDocente);
		
		obj = getGenericDao().findByPrimaryKey(Docente.class, idDocente);
		
		VinculoEmprego vinculo = vinculoDocenteDao.findByRelPessoaPrograma(obj.getRelacionamentoPessoa().getId(), getProgramaAtual().getId());
		obj.setVinculoAtual(vinculo);
		
		obj.setPessoaFisica(new PessoaFisica());
		
		obj.setCategorias(getGenericDao().findByField(DocenteRelacionamentoCategoria.class, "docente.id", obj.getId(), "dtInicio", "asc"));
				
		obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(obj.getPessoa().getId()));
		
		obj.getPessoa().setIdentificadoresRegistrados(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(obj.getPessoa().getId()));
		
		obj.getPessoaFisica().setTituloPessoaFisica(getDao(TituloPessoaFisicaDao.class).findProjetadoTituloMaisRecenteByPessoa(obj.getPessoa().getId()));
		
		obj.setAssociacaoDocenteMinterDinters(getGenericDao().findByField(AssociacaoDocenteMinterDinter.class, "docente.id", obj.getId()));
		
		obj.setSicaBolsaPessoa(new SicaBolsaPessoa());
		obj.getSicaBolsaPessoa().setPessoa(obj.getPessoaFisica());
		obj.getSicaBolsaPessoa().setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(obj.getPessoa().getCPFouPassaporte().getNumeroIdentificadorRegistrado()));
		
		programasIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(getProgramaAtual().getId(), null, true);
		pies = getGenericDao().findByPrimaryKey(obj.getProgramaInstituicaoEnsino());
		
		possuiVinculos =  processadorDocente.validaTransferenciaDocente(obj, new Date());

		if(obj.getVinculoAtual() == null){
			addMensagemErro("O docente não possui vínculo. Favor contactar a CAPES.");
			return "";
		}
		
		vincular = !obj.isVinculado();
		
		dataVinculo = null;
		
		this.existeHistoricoTransferenciaDocente = obj.getAssociacoesDocente().size()>1?true:false;		
		
		return FORM_DOCENTE_IES_TRANSFERENCIA;
	}
	public void verificaVinculos(AjaxBehaviorEvent e) throws NegocioException {
		possuiVinculos =  processadorDocente.validaTransferenciaDocente(obj, dataTransferencia);
	}

	
	
	/**
	 * Inicializa os dados da listagem dos Docentes
	 */
	public void resetDadosListagem(){
		
		programaEmRede = false;
		consultaGeral = true;
		
		checkDocente = false;
		checkCategoria = false;
		checkBolsaProdutividade = false;
        checkInstituicao = false;
        checkMinterDinter = false;
        ies = new InstituicaoEnsino();
		
		nomeDocente = "";
		bolsaProdutividade = "";
		idCategoria = 0;
		
		comboCategoria = new ArrayList<SelectItem>();
		comboMinterDinter = new ArrayList<SelectItem>();
		mapaTurmas = new HashMap<Long, String>();
		mapaTrabalhosConclusao = new HashMap<Long, String>();
		programaMinterDinter = new ProgramaMinterDinter();
		
		categoriaVincular = new CategoriaDocente();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	
	
    public boolean isIesPrincipal(){
        if (getProgramaIesAtual().getPrincipal()!=null)
            return getProgramaIesAtual().getPrincipal();
        return false;
    }
	
	/**
	 * Responsável por voltar para a página de listagem dos Docentes
	 * 
	 * @return
	 */
	public String voltarListagem(){
		return redirect(LISTAGEM);
	}
	
	/**
	 * Carrega os dados do vinculo para desvinculação do Docente
	 * 
	 * @param idRelPessoa
	 * @throws DAOException 
	 * @throws ContentNotFoundException 
	 */
	public String preVinculo() throws DAOException, ContentNotFoundException{
		checkTransacao(TRANSACAO);
		
		long idDocente = getParameterLong("id_docente");
		
		getGenericDao().checkExitencia(Docente.class, idDocente);
		
		obj = getGenericDao().findByPrimaryKey(Docente.class, idDocente);
		
		//////
		obj.setPessoaFisica(new PessoaFisica());
		
		obj.setCategorias(getGenericDao().findByField(DocenteRelacionamentoCategoria.class, "docente.id", obj.getId(), "dtInicio", "asc"));
		
		obj.setVinculoAtual(getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(obj.getRelacionamentoPessoa().getId(), obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
		
		obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(obj.getPessoa().getId()));
		
		obj.getPessoa().setIdentificadoresRegistrados(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(obj.getPessoa().getId()));
		
		obj.getPessoaFisica().setTituloPessoaFisica(getDao(TituloPessoaFisicaDao.class).findProjetadoTituloMaisRecenteByPessoa(obj.getPessoa().getId()));
		
		obj.setAssociacaoDocenteMinterDinters(getGenericDao().findByField(AssociacaoDocenteMinterDinter.class, "docente.id", obj.getId()));
		
		obj.setSicaBolsaPessoa(new SicaBolsaPessoa());
		obj.getSicaBolsaPessoa().setPessoa(obj.getPessoaFisica());
		obj.getSicaBolsaPessoa().setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(obj.getPessoa().getCPFouPassaporte().getNumeroIdentificadorRegistrado()));
		
		programasIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(getProgramaAtual().getId(), null, true);
		pies = getGenericDao().findByPrimaryKey(getProgramaIesAtual());
		
		obj.setAssociacoesDocente(getDao(DocenteDao.class).findAllByDocente(idDocente));
		
		//////
		if(obj.getVinculoAtual() == null){
			addMensagemErro("O docente não possui vínculo. Favor contactar a CAPES.");
			return "";
		}
		
		vincular = !obj.isVinculado();
		
		dataVinculo = null;
		
		return FORM_DOCENTE_IES_TRANSFERENCIA;
	}
	
	
	public String transferir() throws NegocioException, Exception{
		checkTransacao(TRANSACAO);

		if(!validate())
			return null;
		try {
			
			processadorDocente.adicionarAssociacaoDoscenteIesTransferencia(CloneUtil.clone(obj), ies, dataTransferencia,null);		
		} 
		catch (EJBException e) {
			throw new NegocioException(((EJBException) e).getCausedByException().getMessage().replace('[', ' ').replace(']', ' ').replaceAll("mensagem=", " "));
		}
		catch (NegocioException e) {
			throw new NegocioException(e.getListaMensagens());
		}
		catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao tentar transferir o docente.Por favor, verifique e tente novamente");
		}
		
		addMensagemInformacao("Docente transferido com sucesso.");
		
		finalizarOperacao();
		return LISTAGEM;
	}	
	
	private boolean validate() {
		erros = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(ies))
			ValidatorUtil.validateRequired(ies, "Instituição de Ensino", erros);
		if(getDataTransferencia() == null)
			ValidatorUtil.validateRequired(getDataTransferencia(), "Data da Transferência", erros);
		if(!ValidatorUtil.isEmpty(getDataTransferencia())) {
			boolean isValid = ValidatorUtil.validateCampoDate(getDataTransferencia(), "Data da Transferência", erros);
			if(!isValid)
				setDataTransferencia(null);
		}

/*		for(ProjetoPesquisa projetoPesquisa :  obj.getProjetos()){

			if(projetoPesquisa.getDataFim() == null ){
				addMensagemAviso("O docente possui Projetos de pesquisa não encerrados.");
			}

		}
		for( Producao producao : obj.getProducoes()){
			if(producao.getDataExclusao() == null){
				addMensagemAviso("O docente possui Produções não encerradas.");

			}

		}
		for( Orientacao orientacao : obj.getOrientacoes()){

			if(orientacao.getFim() == null){
				addMensagemAviso("O docente possui orientações em andamento.");

			}

		}

		for(DocenteTurma docenteTurma  : obj.getDocentesTurma()){
			if(docenteTurma.getTurma().getDataExclusao() == null){
				addMensagemAviso("O docente possui vínclulo não encerrado com turma(s).");

			}

		}




		for ( TrabalhoConclusao trabalhoConclusao : obj.getTrabalhosConclusao() ) {

			if(trabalhoConclusao.getProducao().getProjeto().getDataFim() == null ) {
				addMensagemAviso("O docente possui Trabalhos de conclusão não encerrados.");

			}
			
		}*/
			
		
		addMensagens(erros);
		
		if(erros.isEmpty())
			return true;
		else 
			return false;
	}
	
	public boolean isCheckDocente() {
		return checkDocente;
	}

	public void setCheckDocente(boolean checkDocente) {
		this.checkDocente = checkDocente;
	}

	public boolean isCheckCategoria() {
		return checkCategoria;
	}

	public void setCheckCategoria(boolean checkCategoria) {
		this.checkCategoria = checkCategoria;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public long getIdCategoria() {
		return idCategoria;
	}

	public void setIdCategoria(long idCategoria) {
		this.idCategoria = idCategoria;
	}

	public List<SelectItem> getComboCategoria() {
		return comboCategoria;
	}

	public void setComboCategoria(List<SelectItem> comboCategoria) {
		this.comboCategoria = comboCategoria;
	}
	
	public List<SelectItem> getComboMinterDinter() {
		return comboMinterDinter;
	}

	public void setComboMinterDinter(List<SelectItem> comboMinterDinter) {
		this.comboMinterDinter = comboMinterDinter;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public boolean isProgramaEmRede() {
		return programaEmRede;
	}

	public void setProgramaEmRede(boolean programaEmRede) {
		this.programaEmRede = programaEmRede;
	}

	public Map<String, Map<String, Map<String, String>>> getMapAtuacaoExterna() {
		return mapAtuacaoExterna;
	}



	public void setMapAtuacaoExterna(
			Map<String, Map<String, Map<String, String>>> mapAtuacaoExterna) {
		this.mapAtuacaoExterna = mapAtuacaoExterna;
	}
	public List<InstituicaoEnsino> getInstituicoesEnsinoOutrasAtuacoes() {
		return instituicoesEnsinoOutrasAtuacoes;
	}

	public void setInstituicoesEnsinoOutrasAtuacoes(
			List<InstituicaoEnsino> instituicoesEnsinoOutrasAtuacoes) {
		this.instituicoesEnsinoOutrasAtuacoes = instituicoesEnsinoOutrasAtuacoes;
	}

	public Map<Long, List<Programa>> getMapaAtuacaoDiscenteIes() {
		return mapaAtuacaoDiscenteIes;
	}

	public void setMapaAtuacaoDiscenteIes(
			Map<Long, List<Programa>> mapaAtuacaoDiscenteIes) {
		this.mapaAtuacaoDiscenteIes = mapaAtuacaoDiscenteIes;
	}

	public Map<Long, List<Programa>> getMapaAtuacaoParticipanteExternoIes() {
		return mapaAtuacaoParticipanteExternoIes;
	}

	public void setMapaAtuacaoParticipanteExternoIes(
			Map<Long, List<Programa>> mapaAtuacaoParticipanteExternoIes) {
		this.mapaAtuacaoParticipanteExternoIes = mapaAtuacaoParticipanteExternoIes;
	}

	public int getAnoReferencias() {
		return anoReferencias;
	}

	public void setAnoReferencias(int anoReferencias) {
		this.anoReferencias = anoReferencias;
	}

	public Map<Long, String> getMapaTurmas() {
		return mapaTurmas;
	}

	public void setMapaTurmas(Map<Long, String> mapaTurmas) {
		this.mapaTurmas = mapaTurmas;
	}

	public Map<Long, String> getMapaTrabalhosConclusao() {
		return mapaTrabalhosConclusao;
	}

	public void setMapaTrabalhosConclusao(Map<Long, String> mapaTrabalhosConclusao) {
		this.mapaTrabalhosConclusao = mapaTrabalhosConclusao;
	}

	public boolean isConsultaGeral() {
		return consultaGeral;
	}

	public void setConsultaGeral(boolean consultaGeral) {
		this.consultaGeral = consultaGeral;
	}

	public List<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<Docente> docentes) {
		this.docentes = docentes;
	}

	public boolean isCheckBolsaProdutividade() {
		return checkBolsaProdutividade;
	}

	public void setCheckBolsaProdutividade(boolean checkBolsaProdutividade) {
		this.checkBolsaProdutividade = checkBolsaProdutividade;
	}

	public String getBolsaProdutividade() {
		return bolsaProdutividade;
	}

	public void setBolsaProdutividade(String bolsaProdutividade) {
		this.bolsaProdutividade = bolsaProdutividade;
	}

	public Date getDataVinculo() {
		return dataVinculo;
	}

	public void setDataVinculo(Date dataVinculo) {
		this.dataVinculo = dataVinculo;
	}

	public boolean isVincular() {
		return vincular;
	}

	public void setVincular(boolean vincular) {
		this.vincular = vincular;
	}

	public LinkedHashMap<Long, List<Docente>> getMapDocentes() {
        return mapDocentes;
    }

    public void setMapDocentes(LinkedHashMap<Long, List<Docente>> mapDocentes) {
        this.mapDocentes = mapDocentes;
    }
    
	public ProgramaMinterDinter getProgramaMinterDinter() {
		return programaMinterDinter;
	}

	public void setProgramaMinterDinter(ProgramaMinterDinter programaMinterDinter) {
		this.programaMinterDinter = programaMinterDinter;
	}
	
	public IdentificadorRegistrado getOrcid() {
		for (IdentificadorRegistrado ir : obj.getPessoa().getIdentificadoresRegistrados()) {
			if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
				return ir;
			}
		}
		return null;
	}

    public boolean isCheckInstituicao() {   return checkInstituicao; }

    public void setCheckInstituicao(boolean checkInstituicao) {     this.checkInstituicao = checkInstituicao;  }

    public InstituicaoEnsino getIes() {    return ies;  }

    public void setIes(InstituicaoEnsino ies) {      this.ies = ies;  }

    public List<SelectItem> getComboIes() {     return comboIes;  }

    public void setComboIes(List<SelectItem> comboIes) {      this.comboIes = comboIes;  }
    
	public boolean isCheckMinterDinter() { return checkMinterDinter; }

	public void setCheckMinterDinter(boolean checkMinterDinter) { this.checkMinterDinter = checkMinterDinter; }

	public CategoriaDocente getCategoriaVincular() {
		return categoriaVincular;
	}

	public void setCategoriaVincular(CategoriaDocente categoriaVincular) {
		this.categoriaVincular = categoriaVincular;
	}
	
	public List<SelectItem> getInstituicoesEnsinoRede() {
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		programasIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(getProgramaAtual().getId(), null, true);
		
		if( ! ValidatorUtil.isEmpty(programasIes)) {
			for(ProgramaInstituicaoEnsino pies : programasIes) {
				SelectItem item = new SelectItem();
				item.setLabel(pies.getInstituicaoEnsino().getNmPessoa() + " ("+pies.getInstituicaoEnsino().getSgInstituicaoEnsino() + ")");
				
				if(pies.getPrincipal()) {
					item.setLabel(item.getLabel() + " (IES PRINCIPAL)"  );
				}
				
				item.setValue(pies.getInstituicaoEnsino().getId());
				itens.add(item);
			}
		}
		
		return itens;
	}

	
	
	public List<ProgramaInstituicaoEnsino> getProgramasIes() {
		return programasIes;
	}

	public void setProgramasIes(List<ProgramaInstituicaoEnsino> programasIes) {
		this.programasIes = programasIes;
	}

	public ProgramaInstituicaoEnsino getPies() {
		return pies;
	}

	public void setPies(ProgramaInstituicaoEnsino pies) {
		this.pies = pies;
	}

	public ProcessadorCadastroDocente getProcessadorDocente() {
		return processadorDocente;
	}

	public void setProcessadorDocente(ProcessadorCadastroDocente processadorDocente) {
		this.processadorDocente = processadorDocente;
	}

	public CorreioEletronico getCorreioEletronico() {
		return correioEletronico;
	}

	public void setCorreioEletronico(CorreioEletronico correioEletronico) {
		this.correioEletronico = correioEletronico;
	}

	public TituloPessoaFisica getTituloPessoaFisica() {
		return tituloPessoaFisica;
	}

	public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
		this.tituloPessoaFisica = tituloPessoaFisica;
	}

	public boolean isExisteHistoricoTransferenciaDocente() {
		return existeHistoricoTransferenciaDocente;
	}

	public void setExisteHistoricoTransferenciaDocente(boolean existeHistoricoTransferenciaDocente) {
		this.existeHistoricoTransferenciaDocente = existeHistoricoTransferenciaDocente;
	}
	
	
	
}
