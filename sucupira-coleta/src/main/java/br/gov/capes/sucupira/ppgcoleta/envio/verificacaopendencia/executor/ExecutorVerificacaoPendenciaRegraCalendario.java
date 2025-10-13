package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.sucupira.ppgcoleta.dao.RegraCalendarioDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraCalendario;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria de Regras de Calendário
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaRegraCalendario extends AbstractExecutorVerificacaoPendencia{

	@Inject
	private RegraCalendarioDao regraDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() throws Exception {

		List<RegraCalendario> regras = regraDao.findProjetadoBySituacaoCalendario(true, parametros.getCalendario().getId());
		
		if(isNotEmpty(regras)){
			/** Executa as regras de verificação */
			for(RegraCalendario rc : regras){

				if(!regraDao.executeRegra(rc, getIdPrograma(), parametros.getCalendario().getId())){
					
					Pendencia pendencias = criarPendencia(rc.getRegraVerificacao().getNome());
					
					if(rc.getRegraVerificacao().isTipoErro()){
						pendencias.addMensagemErro(rc.getRegraVerificacao().getDescricao());
					}else{
						pendencias.addMensagemAviso(rc.getRegraVerificacao().getDescricao());
					}
					
					addPendencia(pendencias);
				}
			}
		}
	}

}
