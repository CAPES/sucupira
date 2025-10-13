package br.gov.capes.comum.ppg_pcn.adapter.negocio;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterNegocio;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SolicitacaoAlteracaoCursoAdapter;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * @author José Arthur
 */
public interface IProcessadorConcluirProposta extends IAdapterNegocio{
	
	public void finalizaConclusaoProposta(SolicitacaoAlteracaoCursoAdapter solAltCurso) throws Exception;

	public void processarConclusao(List<?> fichasPropostas, UsuarioSucupira usuario, boolean reconsideracao) throws Exception;

}
