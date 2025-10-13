package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipacoesPessoaPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class VisualizacaoEgressoMBean extends SucupiraMBean<Egresso> {

	private static final long serialVersionUID = 6207238007181115218L;

	public static final String VIEW = "/coleta_online/egresso/viewEgresso";
	
	private final static String TRANSACAO = "coletaOnline_egresso_gerenciar";
	
	@Inject
    private CorreioEletronicoDao correioEletronicoDao;

    @Inject
    private TituloPessoaFisicaDao tituloPessoaFisicaDao;

    @Inject
    private ProducaoDao producaoDao;


    @Inject
    private DiscenteDao discenteDao;

    @Inject
    private DocenteDao docenteDao;

    @Inject
    private ParticipanteExternoDao participanteExternoDao;

    @Inject
    private DocenteRelacionamentoCategoriaDao docenteRelacionamentoCategoriaDao;

    @Inject
    private ProjetoPesquisaDao projetoPesquisaDao;

    @Inject
    private TrabalhoConclusaoDao trabalhoConclusaoDao;
    
    @Inject
    private DocenteTurmaDao docenteTurmaDao;

    private int anoVisualizacao;


    @PostConstruct
    public void init() throws DAOException {
    	checkTransacao(TRANSACAO);

        getGenericDao().checkExitencia(Egresso.class, getParameterLong("idEgresso"));

        if (ValidatorUtil.isNotEmpty(getParameterInt("ano")))
            anoVisualizacao = getParameterInt("ano");
        else if (isExisteParametro("consultaGeral"))
        	anoVisualizacao = 0;
        else
            anoVisualizacao = CalendarUtil.getAnoAtual();

        objView = getGenericDao().findByPrimaryKey(Egresso.class, getParameterLong("idEgresso"));
        objView.getPessoa().setCorreioEletronico(correioEletronicoDao.findCorreioEletronicoByPessoa(objView.getPessoa().getId()));

        objView.getPessoaFisica().setTituloPessoaFisica(tituloPessoaFisicaDao.findTituloMaisRecenteByPessoaPrograma(objView.getPessoa().getId(), objView.getPrograma().getId()));
        if( ValidatorUtil.isEmpty(objView.getPessoaFisica().getTituloPessoaFisica()) ) {
            objView.getPessoaFisica().setTituloPessoaFisica( tituloPessoaFisicaDao.findTituloMaisRecenteByPessoa(objView.getPessoa().getId()) );
        }

        objView.setParticipacoesPessoaPrograma(new ParticipacoesPessoaPrograma(objView.getPessoa().getId(), objView.getPrograma().getId(), objView.getRelacionamentoPessoa()));
        objView.setMapaMestradoDoutoradoPeriodos(discenteDao.findByPessoaPrograma(objView.getPessoa().getId(), objView.getPrograma().getId()));		        
        objView.getParticipacoesPessoaPrograma().setDocente(docenteDao.findApenasUm(objView.getParticipacoesPessoaPrograma().getIdPessoa(), objView.getParticipacoesPessoaPrograma().getIdPrograma()));
        if (ValidatorUtil.isNotEmpty(objView.getParticipacoesPessoaPrograma().getDocente()))
            docenteRelacionamentoCategoriaDao.fillCategorias(new ArrayList<Docente>(){{add(objView.getParticipacoesPessoaPrograma().getDocente());}}, 0, true);
        objView.getParticipacoesPessoaPrograma().setPartExterno(participanteExternoDao.findByPessoaProgramasAno(objView.getParticipacoesPessoaPrograma().getIdPessoa(), objView.getParticipacoesPessoaPrograma().getIdPrograma(), 0));
    
        objView.setProjetos(projetoPesquisaDao.findByCategoriaPrograma(anoVisualizacao, 0, 0, 0, 0,objView.getId()));
        objView.setProducoes(producaoDao.findQuantitativoProducaoByRelacionamento(0, objView.getRelacionamentoPessoa().getId(), objView.getPrograma().getId(), anoVisualizacao));
        objView.setTrabalhosConclusao(trabalhoConclusaoDao.findByMembroBanca(objView.getRelacionamentoPessoa().getId(), objView.getPrograma().getId(), anoVisualizacao));
        objView.setDocentesTurma(docenteTurmaDao.findDocenteTurmaProjetadoByDocente(objView.getPessoa().getId(), objView.getRelacionamentoPessoa().getId(), objView.getPrograma().getId(), anoVisualizacao));
        
        List<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
		 abreviaturas = getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(objView.getPessoa().getId());
		 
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
		
		objView.getPessoaFisica().setNomesAbreviados(abreviaturas);
    }



    public int getAnoVisualizacao() {
        return anoVisualizacao;
    }

    public void setAnoVisualizacao(int anoVisualizacao) {
        this.anoVisualizacao = anoVisualizacao;
    }
    
    public IdentificadorRegistrado getOrcid() {
		for (IdentificadorRegistrado ir : objView.getPessoa().getIdentificadoresRegistrados()) {
			if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
				return ir;
			}
		}
		return null;
	}
}