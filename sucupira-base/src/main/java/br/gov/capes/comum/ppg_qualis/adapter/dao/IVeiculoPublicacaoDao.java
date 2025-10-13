package br.gov.capes.comum.ppg_qualis.adapter.dao;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IVeiculoPublicacaoDao extends IAdapterDao{
	
	public Map<Long, VeiculoPublicacaoAdapter> findClassificacaoQualisProducoes(long idArea, long idProposta, long idIssn);
	
	public VeiculoPublicacaoAdapter findIdentificadorVeiculoByPropostaProducao(Long idProducao, Long issn);
	
	public IdentificadorVeiculoAdapter findIdentificadorByVeiculo(long idVeiculo);
	
	public String findTituloById(long idVeiculo);
	
	public List<VeiculoPublicacaoAdapter> findByTituloCodigoOtimizado(String nomeCodigo);

	public Collection<?> findByTituloCodigo(String valor);
	
}