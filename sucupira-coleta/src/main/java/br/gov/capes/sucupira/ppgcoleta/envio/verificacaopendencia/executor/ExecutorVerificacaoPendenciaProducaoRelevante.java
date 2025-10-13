package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProducaoRelevanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria Produção Relevante
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaProducaoRelevante extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private ProducaoRelevanteColetaDao producaoRelevanteColetaDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		//this.categoria = ECategoriaVerificacaoPendencia.PRODUCAORELEVANTE;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() {

		Map<TipoProducao, List<ProducaoRelevante>> mapaProducoes = producaoRelevanteColetaDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario());			
			
		for(TipoProducao tipo : mapaProducoes.keySet()){
			Pendencia pendencias = criarPendencia();
			
			if(isEmpty(mapaProducoes.get(tipo))){

				pendencias.addMensagemAviso("Informe ao menos uma produção " + tipo.getNome().toLowerCase() + " como relevante.");
			
			}else if(mapaProducoes.get(tipo).size() > ProducaoRelevante.MAX_PRODUCOES){
				
				pendencias.addMensagemErro(	"A quantidade permitida de produções " + tipo.getNome().toLowerCase() +
											"relevantes deve ser totalizada em " + ProducaoRelevante.MAX_PRODUCOES + ".");
			
			}
			
			addPendencia(pendencias);
		}
			
	}

}
