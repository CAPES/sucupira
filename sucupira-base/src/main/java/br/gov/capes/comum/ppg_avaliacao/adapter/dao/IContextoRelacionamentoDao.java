package br.gov.capes.comum.ppg_avaliacao.adapter.dao;

import java.util.List;

import javax.inject.Named;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Named
public interface IContextoRelacionamentoDao extends IAdapterDao{
	
	public boolean isConsultor(long idPessoa, long[] idTipoEtapa,List<Long> eventosSAE);
	
	public RelacionamentoPessoa findConsultor(long idPessoa, long[] etapasAvaliacao2);
	
	public RelacionamentoPessoa findConsultor(long idPessoa);
	
	public List<AreaAvaliacao> findAreasConsultor(long idConsultor, long[] etapasAvaliacao2, boolean relator);
	
	public List<AreaAvaliacao> findAreasConsultor(long idConsultor);
	
	public boolean isComissaoCTC(long idPessoa);
	
	public RelacionamentoPessoa findConsultorCtc(long idPessoa);
	
	public List<AreaAvaliacao> findAreasConsultorCtc(long idConsultor);
	
	public List<AreaAvaliacao> findAreasConsultorCtcRelator(long idConsultor);
	
}