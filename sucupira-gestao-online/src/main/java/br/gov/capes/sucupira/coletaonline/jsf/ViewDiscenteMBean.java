package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.net.MalformedURLException;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaCnpqDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@RequestScoped
public class ViewDiscenteMBean extends SucupiraMBean<Discente> {
	
	private static final long serialVersionUID = 7827147485396895501L;

	private static final String TRANSACAO_GERENCIAR = "coletaOnline.discentes.gerenciar";
	private static final String TRANSACAO_CONSULTAR = "coletaOnline.consultaGeral.discente";
	private static final String TRANSACAO_VISUALIZAR = "coletaOnline.discentes.visualizar";
	
	@Inject
	private BolsaServiceHelper bolsaServiceHelper;
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private DiscenteSituacaoCursoDao discenteSituacaoCursoDao;
	
	@Inject
	private CorreioEletronicoDao correioEletronicoDao;
	
	@Inject
	private DiscenteIesDao discenteIesDao;
	
	@Inject
	private TrabalhoConclusaoOrientadorDao trabalhoConclusaoOrientadorDao;
	
	@Inject
	private ProjetoPesquisaDao projetoPesquisaDao;
	
	@Inject
	private ProducaoDao producaoDao;
	
	@Inject
	private NomeAbntDao nomeAbntDao;
	
	@Inject
	private ProgramaMinterDinterDao programaMinterDinterDao;

	private TrabalhoConclusaoOrientador trabalhoOrientadorView;

	private boolean programaEmRede;
	
	private Object projetosPesquisa;

	private Object producoes;

	private List<NomeAbnt> abreviaturas;
	
	private DadosBolsaDTO dadosBolsa;
	
	@Inject
	private BolsaCnpqDTO bolsaCnpq;
	
	public void visualizar() throws DAOException, MalformedURLException, NegocioException {
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_VISUALIZAR, TRANSACAO_CONSULTAR);

		long idDiscente = getParameterLong("idDiscente");
		Integer ano = getParameterInt("ano");
		Boolean allAnos = getParameterBoolean("allAnos");
		
		if(allAnos!=null&&allAnos){
			ano = 0;
		}else{
			if(isEmpty(ano))
				ano = CalendarUtil.getAnoAtual();
		}
		
		getGenericDao().checkExitencia(Discente.class, idDiscente);
		
		objView = discenteDao.findByPrimaryKey(Discente.class, idDiscente);
		objView.setDiscenteLegado(new DiscenteLegado());
		objView.setAfastamentos(getDao(DiscenteAfastamentoDao.class).findAfastamentosByDiscente(objView.getId()));
		
		if(objView.getPessoa().getPais() != null && ValidatorUtil.isEmpty(objView.getPessoa().getPais().getNmNacionalidade()))
			objView.getPessoa().getPais().setNmNacionalidade(objView.getPessoa().getPais().getNmPais());
		
		dadosBolsa = populaDadosBolsaPagamentos(objView.getDiscenteLegado(), objView.getPessoa().getDsIdentificadorRegistrado(), objView.getId());
		
		objView.setOrientadores(discenteDao.findOrientadores(objView.getId()));
		objView.setAssociacoesDiscente(discenteIesDao.findAllByDiscente(objView.getId()));
		objView.setDataMatricula(discenteSituacaoCursoDao.findDataMatriculaDiscente(objView.getId()));
		objView.setHistoricoSituacao(discenteSituacaoCursoDao.findAllProjetadoByDiscente(objView.getId()));
		objView.setCorreioDiscente(correioEletronicoDao.findCorreioEletronicoByPessoa(objView.getPessoa().getId()));
		objView.setMinterDinter(programaMinterDinterDao.findByIdDiscente(objView.getId()));
		
		programaEmRede = ProgramaUtil.isProgramaEmAssociacao(objView.getPrograma());
		abreviaturas = nomeAbntDao.findProjetadoByPessoaFisica(objView.getPessoa().getId());
		trabalhoOrientadorView = trabalhoConclusaoOrientadorDao.findByDiscente(objView.getId());
		projetosPesquisa = projetoPesquisaDao.findByCategoriaPrograma(ano, objView.getId(), 0, 0, 0,0);
		producoes = producaoDao.findQuantitativoProducaoByRelacionamento(objView.getPessoa().getId(), 0, objView.getPrograma().getId(), ano);
		
		objView.getPrograma().setSelecionado(programaEmRede);
		
		getGenericDao().detach(objView);
	}
	
	private DadosBolsaDTO populaDadosBolsaPagamentos(DiscenteLegado discenteLegado, String dsIdentificadorRegistrado, long idDiscente) throws NegocioException {
		return bolsaServiceHelper.populaDadosBolsaPagamentos(discenteLegado, dsIdentificadorRegistrado, idDiscente);
	}

	public TrabalhoConclusaoOrientador getTrabalhoOrientadorView() {
		return trabalhoOrientadorView;
	}

	public void setTrabalhoOrientadorView(TrabalhoConclusaoOrientador trabalhoOrientadorView) {
		this.trabalhoOrientadorView = trabalhoOrientadorView;
	}

	public Object getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(Object projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public Object getProducoes() {
		return producoes;
	}

	public void setProducoes(Object producoes) {
		this.producoes = producoes;
	}

	public List<NomeAbnt> getAbreviaturas() {
		return abreviaturas;
	}

	public void setAbreviaturas(List<NomeAbnt> abreviaturas) {
		this.abreviaturas = abreviaturas;
	}

	public boolean isProgramaEmRede() {
		return programaEmRede;
	}

	public void setProgramaEmRede(boolean programaEmRede) {
		this.programaEmRede = programaEmRede;
	}

	public DadosBolsaDTO getDadosBolsa() {
		return dadosBolsa;
	}

	public void setDadosBolsa(DadosBolsaDTO dadosBolsa) {
		this.dadosBolsa = dadosBolsa;
	}
	
	public IdentificadorRegistrado getOrcid() {
		for (IdentificadorRegistrado ir : objView.getPessoa().getIdentificadoresRegistrados()) {
			if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
				return ir;
			}
		}
		return null;
	}

	public BolsaCnpqDTO getBolsaCnpq() {
		return bolsaCnpq;
	}

	public void setBolsaCnpq(BolsaCnpqDTO bolsaCnpq) {
		this.bolsaCnpq = bolsaCnpq;
	}
	
}