package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.HashMap;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipacoesPessoaPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.negocio.PosDocValidador;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class VisualizacaoPosDocMBean extends SucupiraMBean<PosDoc> {

	private static final long serialVersionUID = -3767367831475716238L;

	public static final String VIEW = "/coleta_online/posDoc/viewPosDoc";

    @Inject
    private PosDocValidador posDocValidador;

    @Inject
    private CorreioEletronicoDao correioEletronicoDao;

    @Inject
    private TituloPessoaFisicaDao tituloPessoaFisicaDao;

    @Inject
    private ProducaoDao producaoDao;

    @Inject
    private OrientacaoDao orientacaoDao;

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
    
    @Inject
    private PosDocVinculoDao posDocVinculoDao;

    private int anoVisualizacao;
    private HashMap<Long, Long> qtdOrientacoesPosDoc;

    @PostConstruct
    public void init() throws DAOException {
        posDocValidador.isAutorizadoOperacao();

        long idPosDoc = getParameterLong("idPosDoc");
        
        getGenericDao().checkExitencia(PosDoc.class, idPosDoc);

        if (ValidatorUtil.isNotEmpty(getParameterInt("ano")))
            anoVisualizacao = getParameterInt("ano");

        objView = getGenericDao().findByPrimaryKey(PosDoc.class, idPosDoc);
        objView.setVinculos(posDocVinculoDao.findVinculos(idPosDoc));
        objView.getPessoa().setCorreioEletronico(correioEletronicoDao.findCorreioEletronicoByPessoa(objView.getPessoa().getId()));
        objView.getPessoaFisica().setTituloPessoaFisica(tituloPessoaFisicaDao.findTituloMaisRecenteByPessoa(objView.getPessoa().getId()));

        objView.setParticipacoesPessoaPrograma(new ParticipacoesPessoaPrograma(objView.getPessoa().getId(), objView.getPrograma().getId(), objView.getRelacionamentoPessoa()));
        objView.setMapaMestradoDoutoradoPeriodos(discenteDao.findByPessoaPrograma(objView.getPessoa().getId(), objView.getPrograma().getId()));
        
        objView.getParticipacoesPessoaPrograma().setDocente(docenteDao.findApenasUm(objView.getParticipacoesPessoaPrograma().getIdPessoa(), objView.getParticipacoesPessoaPrograma().getIdPrograma()));
        if (ValidatorUtil.isNotEmpty(objView.getParticipacoesPessoaPrograma().getDocente()))
            docenteRelacionamentoCategoriaDao.fillCategorias(new ArrayList<Docente>(){{add(objView.getParticipacoesPessoaPrograma().getDocente());}}, 0, true);
        objView.getParticipacoesPessoaPrograma().setPartExterno(participanteExternoDao.findByPessoaProgramasAno(objView.getParticipacoesPessoaPrograma().getIdPessoa(), objView.getParticipacoesPessoaPrograma().getIdPrograma(), 0));

        qtdOrientacoesPosDoc = orientacaoDao.findOrientacoesPosDoc(objView.getRelacionamentoPessoa().getId(), anoVisualizacao);
        objView.setProjetos(projetoPesquisaDao.findByCategoriaPrograma(anoVisualizacao, 0, 0, 0, objView.getId(),0));
        objView.setProducoes(producaoDao.findQuantitativoProducaoByRelacionamento(0, objView.getRelacionamentoPessoa().getId(), objView.getPrograma().getId(), anoVisualizacao));
        objView.setTrabalhosConclusao(trabalhoConclusaoDao.findByMembroBanca(objView.getRelacionamentoPessoa().getId(), objView.getPrograma().getId(), anoVisualizacao));
        objView.setDocentesTurma(docenteTurmaDao.findDocenteTurmaProjetadoByDocente(objView.getPessoa().getId(), objView.getRelacionamentoPessoa().getId(), objView.getPrograma().getId(), anoVisualizacao));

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