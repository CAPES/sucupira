package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipacoesPessoaPrograma;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Named
@ViewScoped
public class EgressoPublicoMBean extends BaseConsultaPublicaMBean<Egresso>  {
	
	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/egresso/listaEgresso";
	private final static String VIEW = "/public/consultas/coleta/egresso/viewEgresso";
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;

	private boolean checkNome;
	private boolean checkNivel;
	private String nomeEgresso;
	private long idNivel;
	
	private String nomeConsulta;
	private long idNivelConsulta;
	
	private List<Egresso> egressos;
	
	private int anoVisualizar;
	private Egresso egressoView;
	
	

	public EgressoPublicoMBean() throws Exception {
		reset();
	}
	
	public void reset() throws Exception {
		
		resetCamposBase();
		
		checkNome = false;
		checkNivel = false;
		
		nomeEgresso = "";
		idNivel = 0;
		
		egressos = new ArrayList<Egresso>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
		
	}
	
	/**
	 * Método responsável por recuperar os filtros inseridos na tela inicial do portal público através de sessão
	 * 
	 * @throws Exception
	 */
	@PostConstruct
	public void recuperaFiltro() throws Exception {
		primeiraConsulta = !getParameterBoolean("popup");
		
		if (primeiraConsulta) {
			ano = filtroConsulta.recuperaAno();
			instituicaoEnsino = filtroConsulta.recuperaIes();
			if (instituicaoEnsino.getId() > 0)
				atualizarProgramas(null);
			programa = filtroConsulta.recuperaPrograma();
			
			if(ValidatorUtil.isNotEmpty(ano) && ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa))
				consultar();
		}
	}
	
	public boolean validate() throws DAOException {
		
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		if (checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nomeEgresso, "Nome", lista);
		
		if (checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(idNivel, "Nível", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();		
	}
	
	public void consultar() throws DAOException {
		
		egressos = new ArrayList<Egresso>();
		
		if (!validate())
			return;
		
		setPaginacao(new PaginacaoListagem(1));
		
		nomeConsulta = "";
		idNivelConsulta = 0;
		
		if (checkNome)
			nomeConsulta = nomeEgresso;
		
		if (checkNivel)
			idNivelConsulta = idNivel;
		
		carregarDadosListagem();
		
		if (egressos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
	}
	
	public void carregarDadosListagem() {
		
		egressos = getDao(EgressoDao.class).findGeral(ano, nomeConsulta, null, idNivelConsulta, programa.getId(), instituicaoEnsino.getId(), true, getPaginacao(), false, true);
		
	}
	
	public String visualizar() {
		
		getGenericDao().checkExitencia(Egresso.class, getParameterLong("idEgresso"));

		if (ValidatorUtil.isNotEmpty(getParameterInt("ano")))
		    anoVisualizar = getParameterInt("ano");
		else
		    anoVisualizar = CalendarUtil.getAnoAtual();
		
		egressoView = getGenericDao().findByPrimaryKey(Egresso.class, getParameterLong("idEgresso"));
		
		egressoView.getPessoaFisica().setTituloPessoaFisica(getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoaPrograma(egressoView.getPessoa().getId(), egressoView.getPrograma().getId()));
        if( ValidatorUtil.isEmpty(egressoView.getPessoaFisica().getTituloPessoaFisica()) ) {
            egressoView.getPessoaFisica().setTituloPessoaFisica( getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(egressoView.getPessoa().getId()) );
        }
        
        egressoView.setParticipacoesPessoaPrograma(new ParticipacoesPessoaPrograma(egressoView.getPessoa().getId(), egressoView.getPrograma().getId(), egressoView.getRelacionamentoPessoa()));
        egressoView.setMapaMestradoDoutoradoPeriodos(getDao(DiscenteDao.class).findByPessoaPrograma(egressoView.getPessoa().getId(), egressoView.getPrograma().getId()));		        
        egressoView.getParticipacoesPessoaPrograma().setDocente(getDao(DocenteDao.class).findApenasUm(egressoView.getParticipacoesPessoaPrograma().getIdPessoa(), egressoView.getParticipacoesPessoaPrograma().getIdPrograma()));
        if (ValidatorUtil.isNotEmpty(egressoView.getParticipacoesPessoaPrograma().getDocente()))
        	getDao(DocenteRelacionamentoCategoriaDao.class).fillCategorias(new ArrayList<Docente>(){{add(egressoView.getParticipacoesPessoaPrograma().getDocente());}}, 0, true);
        egressoView.getParticipacoesPessoaPrograma().setPartExterno(getDao(ParticipanteExternoDao.class).findByPessoaProgramasAno(egressoView.getParticipacoesPessoaPrograma().getIdPessoa(), egressoView.getParticipacoesPessoaPrograma().getIdPrograma(), 0));
        
        List<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
		abreviaturas = getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(egressoView.getPessoa().getId());
		 
		boolean existeAbreviaturaPrincipal = false;
		for(NomeAbnt n : abreviaturas){
			if(!existeAbreviaturaPrincipal && n.getInPrincipal().equals('S')){
				n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
				existeAbreviaturaPrincipal = true;
			}
			else{
				n.setNomeAbntPrincipal(false);
			}
		}
		
		egressoView.getPessoaFisica().setNomesAbreviados(abreviaturas);
		
		return null;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public String getNomeEgresso() {
		return nomeEgresso;
	}

	public void setNomeEgresso(String nomeEgresso) {
		this.nomeEgresso = nomeEgresso;
	}

	public long getIdNivel() {
		return idNivel;
	}

	public void setIdNivel(long idNivel) {
		this.idNivel = idNivel;
	}

	public String getNomeConsulta() {
		return nomeConsulta;
	}

	public void setNomeConsulta(String nomeConsulta) {
		this.nomeConsulta = nomeConsulta;
	}
	
	public long getIdNivelConsulta() {
		return idNivelConsulta;
	}

	public void setIdNivelConsulta(long idNivelConsulta) {
		this.idNivelConsulta = idNivelConsulta;
	}

	public List<Egresso> getEgressos() {
		return egressos;
	}

	public void setEgressos(List<Egresso> egressos) {
		this.egressos = egressos;
	}

	public int getAnoVisualizar() {
		return anoVisualizar;
	}

	public void setAnoVisualizar(int anoVisualizar) {
		this.anoVisualizar = anoVisualizar;
	}

	public Egresso getEgressoView() {
		return egressoView;
	}

	public void setEgressoView(Egresso egressoView) {
		this.egressoView = egressoView;
	}
	
	
	
}
