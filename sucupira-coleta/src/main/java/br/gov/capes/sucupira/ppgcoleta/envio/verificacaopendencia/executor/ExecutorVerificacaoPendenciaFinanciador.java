package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.FinanciadorColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria financiador
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaFinanciador extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private FinanciadorColetaDao financiadorColetaDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.FINANCIADOR;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() {
		
		List<ProgramaFinanciador> financiadores = financiadorColetaDao.findByPrograma(parametros.getPrograma().getId());
		
		if(isNotEmpty(financiadores)){
			
			for(ProgramaFinanciador pf : financiadores){
				Pendencia pendencia = criarPendencia(pf.getFinanciador().getNome().toUpperCase(), pf.getFinanciador());
				
				if(pf.getFinanciador().getDhFim() != null){
					pendencia.addMensagemErro("O financiador " + pf.getFinanciador().getNome().toUpperCase() + " foi removido pela CAPES.");
				}
				
				if(pf.getFinanciador().getPessoa().getId() == Pessoa.ID_CAPES && isEmpty(pf.getProgramaCapes())){
					pendencia.addMensagemErro("O financiador " + pf.getFinanciador().getNome().toUpperCase() + " não possui programa de fomento.");
				}
				
				if(pf.getFinanciador().getPessoa().getId() != Pessoa.ID_CAPES && isEmpty(pf.getProgramaExterno())){
					pendencia.addMensagemErro("O financiador " + pf.getFinanciador().getNome().toUpperCase() + " não possui programa de fomento externo.");
				}
				
				if(pf.getProgramaExterno() != null && pf.getProgramaExterno().getDataFim() != null){
					pendencia.addMensagemErro(	"O programa de fomento externo " + 
												pf.getProgramaExterno().getNmProgramaExterno().toUpperCase() + 
												" foi removido pela CAPES.");
				}
				
				addPendencia(pendencia);
			}
			
		}
		
	}
	
}
