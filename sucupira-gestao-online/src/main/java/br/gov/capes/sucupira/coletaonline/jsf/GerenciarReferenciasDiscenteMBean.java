package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;

@Named
@SessionScoped
public class GerenciarReferenciasDiscenteMBean extends AbstractCadastroPessoaMBean<Discente>{
	
	public final static String GERENCIAR_REFERENCIAS = "/coleta_online/discente/gerenciarReferencias";

	private final static String TRANSACAO_REFERENCIAS = "coletaOnline_discentes_gerenciarReferencias";
	
	/** Projetos de pesquisa associados ao Discente.*/
	private List<ProjetoPesquisa> projetosPesquisa;

	/** Produções intelecruais associadas ao Discente.*/
	private List<Producao> producoes;

	/** Trabalhos de Conclusão associados ao Discente */
	private List<TrabalhoConclusao> trabalhosConclusao;

	/** Turmas associadas ao Discente */
	private List<DocenteTurma> turmas;

	/** Mapa de turmas associadas ao Discente */
	private HashMap<Long, String> mapaTurmas;
	
	/** Guarda o atual programa minter dinter do discente antes de ser alterado */
	private ProgramaMinterDinter minterDinterAtual;
	
	private int ano;
	
	private Map<Long, List<Date>> datasMembro = new HashMap<Long, List<Date>>();

	private boolean checkAno,checkPeriodo;
	
	private Date dataInicial, dataFinal;

	@Override
	public String preAlterar() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * Método responsável por inicializar o gerenciamento de referências
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String preGerenciarReferencias() throws DAOException{
		long idDiscente = getParameterLong("id_discente");
		checkPeriodo = false;
		checkAno = true;
		ano = CalendarUtil.getAnoAtual();
		datasMembro = new HashMap<Long, List<Date>>();

		obj = getGenericDao().findByPrimaryKey(Discente.class, idDiscente);
		obj.getPessoa().getPais();
		obj.getPessoa().getPaisExpedidor();
		obj.getPessoa().setIdentificadoresRegistrados(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(obj.getPessoa().getId()));
		obj.setIdentificador(obj.getPessoa().getCPFouPassaporte());
		obj.setCorreioDiscente(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
		obj.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(obj.getId()));
		atualizarReferencias();
		return GERENCIAR_REFERENCIAS;
	}

	public boolean isDesabilitarAlteracaoDadosOutrasIes(Discente d) throws DAOException {		
		return  getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && !getProgramaIesAtual().getPrincipal() && //É coordenador local 
				getProgramaIesAtual().getInstituicaoEnsino().getId() != d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId() && //Alterando docente que não é da Ies do Coordenador
				!isPermiteCoordLocalAlterarDiscentesOutrasIes();
	}

	
	/**
	 * Método responsável pela atualização dos dados de referências 
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String atualizarReferencias() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO_REFERENCIAS);		
		ListaMensagens lista = new ListaMensagens();

		if(checkAno){
			setDataInicial(null);
			setDataFinal(null);
		}

		if(checkPeriodo && validaPeriodo() ){
		    ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista );
			projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaProgramaPeriodo(dataInicial, dataFinal, 0, obj.getId(), 0, 0, 0, 0);
			producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamentoPeriodo(obj.getPessoa().getId(),0, obj.getPrograma().getId(), dataInicial, dataFinal);
			turmas = getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocentePeriodo(obj.getPessoa().getId(), 0,
					obj.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getPrograma().getId(), dataInicial,dataInicial);

		} else if (checkAno) {
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(ano, obj.getId(), 0, 0, 0,0);

		producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(obj.getPessoa().getId(),0, obj.getPrograma().getId(), ano);
		turmas = getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocente(	obj.getPessoa().getId(), 0, 
					obj.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getPrograma().getId(), ano);
		}

		List<MembroProjeto> vinculos = getDao(MembroProjetoDao.class).findByCategoriaPrograma(obj.getId(), 0, 0, 0, 0);

		carregaDatasMembro(vinculos);

		trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByDiscente(	obj.getPessoa().getId(), 0, 
				obj.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getPrograma().getId(), ano, dataInicial, dataFinal );

		// Se tiver turmas, verificar quais sao os seus cursos e entao o nivel de ensino da turma
		if (!ValidatorUtil.isEmpty(turmas)){
			HashSet<Long> idsTurma = new HashSet<Long>();
			for (DocenteTurma dt : turmas){
				idsTurma.add(dt.getTurma().getId());
			}
			mapaTurmas = getDao(DocenteTurmaDao.class).findGrauAcademicoTurma(idsTurma);
		}
		return null;
	}
	private void carregaDatasMembro(List<MembroProjeto> vinculos) {
		List<Date> periodo = null;
		for (MembroProjeto membroProjeto : vinculos) {
			periodo = new ArrayList<Date>();
			periodo.add(membroProjeto.getDataInicio());
			periodo.add(membroProjeto.getDataFim());
			datasMembro.put(membroProjeto.getProjeto().getId(), periodo);
		}
	}
	
	public Date getMembroDataInicio(Long idProjetoPesquisa) {
		if(!datasMembro.isEmpty())
			return datasMembro.get(idProjetoPesquisa).get(0);
		else
			return null;
	}
	
	public Date getMembroDataFim(Long idProjetoPesquisa) {
		if(!datasMembro.isEmpty())
			return datasMembro.get(idProjetoPesquisa).get(1);
		else
			return null;
	}

	public List<ProjetoPesquisa> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public List<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public List<DocenteTurma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<DocenteTurma> turmas) {
		this.turmas = turmas;
	}

	public HashMap<Long, String> getMapaTurmas() {
		return mapaTurmas;
	}

	public void setMapaTurmas(HashMap<Long, String> mapaTurmas) {
		this.mapaTurmas = mapaTurmas;
	}

	public ProgramaMinterDinter getMinterDinterAtual() {
		return minterDinterAtual;
	}

	public void setMinterDinterAtual(ProgramaMinterDinter minterDinterAtual) {
		this.minterDinterAtual = minterDinterAtual;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public boolean isCheckAno() {
		return checkAno;
	}
	
	public void setCheckAno(boolean checkAno) {
		this.checkPeriodo = !checkAno;
		this.checkAno = checkAno;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkAno = !checkPeriodo;
		this.checkPeriodo = checkPeriodo;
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

	public void limpaPeriodo(){
		dataInicial = null;
		dataFinal = null;
		ano = CalendarUtil.getAnoAtual();
	}

	private boolean validaPeriodo(){
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		if(ValidatorUtil.isEmpty(dataInicial) && ValidatorUtil.isEmpty(dataFinal))
			lista.addErro("Data de inicio e fim de período: campo selecionado deve ser de preenchimento obrigatório");
		addMensagemErro(lista);
		return lista.isEmpty();
	}
}
