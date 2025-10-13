package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducaoRelevante;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProducaoRelevanteColetaDao;

/**
 * Executor responsável por extrair as informações das Produções Relevantes para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosProducaoRelevante extends AbstractExecutorColetaDados {

	@Inject
	private ProducaoRelevanteColetaDao producaoRelevanteColetaDao;
	
	@Override
	public void executarColetaDados() {

		Map<TipoProducao, List<ProducaoRelevante>> mapaProducoes = producaoRelevanteColetaDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario());
		
		List<ProducaoRelevante> producoes = new ArrayList<ProducaoRelevante>();
		
		for(TipoProducao tipo : mapaProducoes.keySet()){
			producoes.addAll(mapaProducoes.get(tipo));
		}
		
		for(ProducaoRelevante producao : producoes){
			
			AddProducaoRelevante addProducao = coletarProducaoRelevante(producao);
			getDadosEnvioColeta().getListaAddProducaoRelevante().add(addProducao);
			
		}
		
	}

	/**
	 * Coleta a produção relevante e transforma em uma AddProducaoRelevante
	 * @param producao
	 * @return
	 */
	public AddProducaoRelevante coletarProducaoRelevante(ProducaoRelevante producao) {
		AddProducaoRelevante addProducao = new AddProducaoRelevante();
		addProducao.setIdProducaoRelevante(producao.getId());
		addProducao.setIdProducaoIntelectual(producao.getProducao().getId());
		addProducao.setNrOrdem(producao.getNrOrdem());
		return addProducao;
	}

}
