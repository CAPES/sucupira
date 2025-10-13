package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class VisualizacaoDiligenciaMBean extends SucupiraMBean<AbstractDiligencia> {

	@Inject
	private DiligenciaPropostaDao dao;
	
	/**
	 * Método responsável por visualizar as Diligências
	 * 
	 * @param diligencia
	 * @param acessoPublico
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public void visualizar(){
		
		Long idDiligencia = getParameterLong("diligencia");
		Long idTipoDiligencia = getParameterLong("tipoDiligencia");
		
		boolean isPublico = false;
		if (isExisteParametro("publico"))
			isPublico = getParameterBoolean("publico");
		
		if (idTipoDiligencia == TipoDiligencia.DILIGENCIA_PROPOSTA){
			getGenericDao().checkExitencia(DiligenciaProposta.class, idDiligencia);
			obj = dao.findById(idDiligencia);
		} else
			throw new ContentNotFoundException("Não é possível visualizar essa diligência.");
		
		if (isPublico)
			recuperarInformacoesPublico(obj);
		else
			recuperarInformacoes(obj);
	}
	
	/**
	 * Método responsável por recuperar informações referentes as propostas de diligências
	 * 
	 * @param abstractDiligencia
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarInformacoes(AbstractDiligencia abstractDiligencia) {
		
		if (abstractDiligencia.isDiligenciaProposta()){
			
			Long idProposta = ((DiligenciaProposta) abstractDiligencia).getProposta().getId();
			((DiligenciaProposta) abstractDiligencia).setProposta(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(idProposta));
			((DiligenciaProposta) abstractDiligencia).getProposta().setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", idProposta));
			
			long idIes = ((DiligenciaProposta) abstractDiligencia).getProposta().getIntituicaoEnsino().getInstituicao().getId();
			((DiligenciaProposta) abstractDiligencia).getProposta().getIntituicaoEnsino().setProReitor(getDao(ProReitorDao.class).findByIes(idIes));
		}

		Long idDiligencia = abstractDiligencia.getDiligencia().getId();
		abstractDiligencia.setDiligencia(getGenericDao().findByPrimaryKey(Diligencia.class, idDiligencia));
		abstractDiligencia.setSubDiligencias(getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(idDiligencia, null, null));
		
		for (SubDiligencia sub : abstractDiligencia.getSubDiligencias()){
			sub.setDocumentos(getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", sub.getId()));
			sub.setHistorico(getGenericDao().findByField(SituacaoSubDiligencia.class, "subDiligencia.id", sub.getId(),"dataCadastro","DESC"));
			
			recuperarJustificativaSubDiligencia(sub);
		}
		
	}
	
	/**
	 * Método responsável por recuperar informações referentes as propostas de diligências
	 * 
	 * @param abstractDiligencia
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarInformacoesPublico(AbstractDiligencia abstractDiligencia) {
		if (abstractDiligencia.isDiligenciaProposta()){
			
			Long idProposta = ((DiligenciaProposta) abstractDiligencia).getProposta().getId();
			((DiligenciaProposta) abstractDiligencia).setProposta(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(idProposta));
			((DiligenciaProposta) abstractDiligencia).getProposta().setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", idProposta));
			
			long idIes = ((DiligenciaProposta) abstractDiligencia).getProposta().getIntituicaoEnsino().getInstituicao().getId();
			((DiligenciaProposta) abstractDiligencia).getProposta().getIntituicaoEnsino().setProReitor(getDao(ProReitorDao.class).findByIes(idIes));
		}
		
		Long idDiligencia = abstractDiligencia.getDiligencia().getId();
		abstractDiligencia.setDiligencia(getGenericDao().findByPrimaryKey(Diligencia.class, idDiligencia));
		abstractDiligencia.setSubDiligencias(getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(idDiligencia, null, null));
		
		Map<Long, List<SituacaoSubDiligencia>> historicos = getDao(SubDiligenciaDao.class).findHistoricoPublicoByDiligencia(idDiligencia);
		
		for (SubDiligencia sub : abstractDiligencia.getSubDiligencias()){
			sub.setDocumentos(getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", sub.getId()));
			if (historicos.containsKey(sub.getId()))
				sub.setHistorico(historicos.get(sub.getId()));
			
			recuperarJustificativaSubDiligencia(sub);
		}
		
	}
	
	/**
	 * Método responsável por recuperar as justificativas referentes a sub diligência
	 * 
	 * @param sub
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarJustificativaSubDiligencia(SubDiligencia sub){
		if (sub.getSituacaoSubDiligencia().getTipo().isDiligenciaAprovada())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
		else if(sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCoordArea())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA));
		else if(sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCapes())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
		else
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), null));
	}
	
	/**
	 * Responsável por verificar se o usuário pode visualizar a pessoa que realizou a operação sobre a diligência.
	 */
	public boolean isPermiteVisualizarUsuarioHistorico(){
		if((getUsuarioLogado() != null && getModuloObjAtual().isPortalProReitor()) || (getUsuarioPublico() != null))
			return false;
		return true;
	}
	
}
