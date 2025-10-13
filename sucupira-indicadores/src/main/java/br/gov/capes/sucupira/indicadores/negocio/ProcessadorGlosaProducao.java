package br.gov.capes.sucupira.indicadores.negocio;

import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.indicadores.dao.GlosaProducaoDao;
import br.gov.capes.sucupira.indicadores.dominio.HistoricoGlosaProducao;
import br.gov.capes.sucupira.indicadores.dominio.ProducaoAmbigua;
import br.gov.capes.sucupira.indicadores.dominio.SituacaoGlosa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Processador que realiza as operações relacionadas ao histórico de glosa de produções
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorGlosaProducao extends ProcessadorCadastro {

	public void cadastrar(HistoricoGlosaProducao historico) throws DAOException, NegocioException{
		
		validate(historico);
				
		long maxVersao = getDao(GlosaProducaoDao.class).findMaxVersaoByAddProducao(historico.getIdAddProducao());
		
		historico.setNrVersao(maxVersao+1);
		
		save(historico);
		
		if(historico.getSituacaoGlosa().isHomologadoCoordenador())
			genericDao.updateField(AddProducao.class, historico.getIdAddProducao(), "in_glosa", historico.isAdicionou());
		
	}
	
	public void validate(HistoricoGlosaProducao historico) throws NegocioException{
		if(ValidatorUtil.isEmpty(historico.getTipoGlosa().getId()))
			throw new NegocioException("Tipo de glosa não informado.");
		
	}
	
	public void homologarGlosaEstorno(List<ProducaoAmbigua> producoes) throws DAOException{
		
		for(ProducaoAmbigua pa: producoes){			
			genericDao.updateField(AddProducao.class, pa.getProducao().getId(), "in_glosa", pa.getHistorico().isAdicionou());
			genericDao.updateField(HistoricoGlosaProducao.class, pa.getHistorico().getId(), "id_situacao_glosa", SituacaoGlosa.HOMOLOGADO_COORDENADOR);
		}
	}
	
	public void recusarGlosaEstorno(List<ProducaoAmbigua> producoes) throws DAOException{
		for(ProducaoAmbigua pa: producoes)
			genericDao.updateField(HistoricoGlosaProducao.class, pa.getHistorico().getId(), "id_situacao_glosa", SituacaoGlosa.RECUSADO_COORDENADOR);
		
	}
	
}
