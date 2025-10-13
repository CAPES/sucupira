package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipacoesPessoaPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Named
@ViewScoped
public class PosDocPublicoMBean extends BaseConsultaPublicaMBean<PosDoc>  {
	
	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/pos-doc/listaPosDoc";
	private final static String VIEW = "/public/consultas/coleta/pos-doc/viewPosDoc";
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	private boolean checkNome;
	
	private String nomeConsulta;
	
	private String nomePosDoc;
	
	private int anoVisualizar;
	
	private List<PosDoc> listaPosDoc;
	
	private PosDoc posDocView;
	private HashMap<Long, Long> qtdOrientacoesPosDoc;
	
	public PosDocPublicoMBean() throws Exception {
		reset();
	}
	
	public void reset() throws Exception {
		
		resetCamposBase();
		
		checkNome = false;
		
		nomeConsulta = "";
		listaPosDoc = new ArrayList<PosDoc>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
		
	}
	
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
			ValidatorUtil.validateRequiredFiltroBusca(nomePosDoc, "Nome", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public void consultar() throws DAOException {
		
		listaPosDoc = new ArrayList<>();
		
		if (!validate())
			return;
		
		setPaginacao(new PaginacaoListagem(1));
		
		nomeConsulta = "";
		
		if (checkNome)
			nomeConsulta = nomePosDoc;
		
		carregarDadosListagem();
		
		if (listaPosDoc.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
	}
	
	public void carregarDadosListagem() {
		
		listaPosDoc = getDao(PosDocDao.class).findGeral(ano, null, null, instituicaoEnsino.getId(), programa.getId(), nomeConsulta, null, getPaginacao());
		
	}
	
	public String visualizar() throws DAOException, ConfiguracaoAmbienteException {
		long idPosDoc = getParameterLong("idPosDoc");
		
		getGenericDao().checkExitencia(PosDoc.class, idPosDoc);
		
		if (getParameterInt("anoVisualizar") == null)
			anoVisualizar = ano;
		else
			anoVisualizar = getParameterInt("anoVisualizar");
		
		getGenericDao().checkExitencia(PosDoc.class, idPosDoc);
        
        posDocView = getGenericDao().findByPrimaryKey(PosDoc.class, idPosDoc);
        posDocView.setVinculos(getDao(PosDocVinculoDao.class).findVinculos(idPosDoc));
        posDocView.getPessoaFisica().setTituloPessoaFisica(getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(posDocView.getPessoa().getId()));

        posDocView.setParticipacoesPessoaPrograma(new ParticipacoesPessoaPrograma(posDocView.getPessoa().getId(), posDocView.getPrograma().getId(), posDocView.getRelacionamentoPessoa()));
        posDocView.setMapaMestradoDoutoradoPeriodos(getDao(DiscenteDao.class).findByPessoaPrograma(posDocView.getPessoa().getId(), posDocView.getPrograma().getId()));
        
        posDocView.getParticipacoesPessoaPrograma().setDocente(getDao(DocenteDao.class).findApenasUm(posDocView.getParticipacoesPessoaPrograma().getIdPessoa(), posDocView.getParticipacoesPessoaPrograma().getIdPrograma()));
        if (ValidatorUtil.isNotEmpty(posDocView.getParticipacoesPessoaPrograma().getDocente()))
        	getDao(DocenteRelacionamentoCategoriaDao.class).fillCategorias(new ArrayList<Docente>(){{add(posDocView.getParticipacoesPessoaPrograma().getDocente());}}, 0, true);
        posDocView.getParticipacoesPessoaPrograma().setPartExterno(getDao(ParticipanteExternoDao.class).findByPessoaProgramasAno(posDocView.getParticipacoesPessoaPrograma().getIdPessoa(), posDocView.getParticipacoesPessoaPrograma().getIdPrograma(), 0));

        qtdOrientacoesPosDoc = getDao(OrientacaoDao.class).findOrientacoesPosDoc(posDocView.getRelacionamentoPessoa().getId(), anoVisualizar);
		
        List<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
		 abreviaturas = getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(posDocView.getPessoa().getId());
		 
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
		
		posDocView.getPessoaFisica().setNomesAbreviados(abreviaturas);
		
		return null;
	}
	
	public long getQtdOrientacoesMestradoAcademico() {
        if (!qtdOrientacoesPosDoc.containsKey(GrauAcademico.MESTRADO_ACADEMICO))
            return 0;
        return qtdOrientacoesPosDoc.get(GrauAcademico.MESTRADO_ACADEMICO);
    }

    public long getQtdOrientacoesMestradoProfissional() {
        if (!qtdOrientacoesPosDoc.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL))
            return 0;
        return qtdOrientacoesPosDoc.get(GrauAcademico.MESTRADO_PROFISSIONAL);
    }

    public long getQtdOrientacoesDoutoradoAcademico() {
        if (!qtdOrientacoesPosDoc.containsKey(GrauAcademico.DOUTORADO))
            return 0;
        return qtdOrientacoesPosDoc.get(GrauAcademico.DOUTORADO);
    }

    public long getQtdOrientacoesDoutoradoProfissional() {
        if (!qtdOrientacoesPosDoc.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))
            return 0;
        return qtdOrientacoesPosDoc.get(GrauAcademico.DOUTORADO_PROFISSIONAL);
    }		

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public String getNomePosDoc() {
		return nomePosDoc;
	}

	public void setNomePosDoc(String nomePosDoc) {
		this.nomePosDoc = nomePosDoc;
	}

	public List<PosDoc> getListaPosDoc() {
		return listaPosDoc;
	}

	public void setListaPosDoc(List<PosDoc> listaPosDoc) {
		this.listaPosDoc = listaPosDoc;
	}

	public String getNomeConsulta() {
		return nomeConsulta;
	}

	public void setNomeConsulta(String nomeConsulta) {
		this.nomeConsulta = nomeConsulta;
	}

	public int getAnoVisualizar() {
		return anoVisualizar;
	}

	public void setAnoVisualizar(int anoVisualizar) {
		this.anoVisualizar = anoVisualizar;
	}

	public PosDoc getPosDocView() {
		return posDocView;
	}

	public void setPosDocView(PosDoc posDocView) {
		this.posDocView = posDocView;
	}

	public HashMap<Long, Long> getQtdOrientacoesPosDoc() {
		return qtdOrientacoesPosDoc;
	}

	public void setQtdOrientacoesPosDoc(HashMap<Long, Long> qtdOrientacoesPosDoc) {
		this.qtdOrientacoesPosDoc = qtdOrientacoesPosDoc;
	}
	
	
	
	
	

}
