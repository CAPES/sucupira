package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.sql.SQLException;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.LinhaPesquisaColetaDao;

/**
 * Executor responsável por extrair as informações das Linhas de Pesquisa para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosLinhaPesquisa extends AbstractExecutorColetaDados{
	
	@Inject
	private LinhaPesquisaColetaDao linhaPesquisaColetaDao;
	
	@Override
	public void executarColetaDados() throws SQLException {
		
		List<LinhaPesquisa> linhas = linhaPesquisaColetaDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario(), true);
		
		for(LinhaPesquisa linha : linhas){
			
			AddContexto addContexto = coletaLinhaPesquisa(linha);
			getDadosEnvioColeta().getListaAddContexto().add(addContexto);
			
		}
		
	}
	
	/**
	 * Coleta os dados da linha de pesquisa para o AddContexto
	 * @param linha
	 * @return
	 */
	public AddContexto coletaLinhaPesquisa(LinhaPesquisa linha){
		AddContexto addContexto = new AddContexto();
		
		addContexto.setIdAreaConcentracao(linha.getAreaConcentracaoPrograma().getId());
		addContexto.setNomeAreaConcentracao(linha.getAreaConcentracaoPrograma().getNome());
		addContexto.setDataInicioArea(linha.getAreaConcentracaoPrograma().getDataInclusao());
		addContexto.setDataFimArea(linha.getAreaConcentracaoPrograma().getDataExclusao());
		
		addContexto.setIdLinhaPesquisa(linha.getId());
		addContexto.setNomeLinhaPesquisa(linha.getNome().trim());
		addContexto.setDescricaoLinhaPesquisa(linha.getDescricao());
		addContexto.setDataInicioLinha(linha.getDhInicio());
		addContexto.setDataFimLinha(linha.getDhFim());
		
		return addContexto;
	}

}
