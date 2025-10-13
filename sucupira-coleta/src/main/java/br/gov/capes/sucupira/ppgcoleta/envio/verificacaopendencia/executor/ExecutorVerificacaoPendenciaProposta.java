package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ConteudoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria de proposta de programa
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaProposta extends AbstractExecutorVerificacaoPendencia {
	
	@Inject
	private FormularioMetadadoProgramaDao formularioMetadadoProgramaDao;
	
	@Inject
	private ConteudoMetadadoDao conteudoMetadadoDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.PROPOSTA;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() {
		
		List<MetadadosPrograma> metadados = new ArrayList<MetadadosPrograma>();
		
		FormularioMetadadoPrograma formulario = formularioMetadadoProgramaDao.findProjetadoColetaOnline(getAnoBaseCalendario(), 0, getIdModalidade(), 
				isProgramaEmRede(), isProgramaFormacao());
		if(formulario != null && ValidatorUtil.isNotEmpty(formulario.getMetadados())){
			metadados = formulario.getMetadados();
		}
		
		Pendencia pendencia = criarPendencia();
		
		if(isEmpty(metadados)){
			pendencia.addMensagemAviso("O programa deve possuir proposta.");
		}else{
			
			List<DetalheMetadadoPrograma> detalhes = new ArrayList<DetalheMetadadoPrograma>();
			for(MetadadosPrograma m : metadados)
				detalhes.addAll(m.getDetalhesMetadadoPrograma());
			
			long qtdConteudos = conteudoMetadadoDao.findQuantidadeRespostasPreenchidas(detalhes, parametros.getPrograma().getId());
			if(qtdConteudos < detalhes.size()){
				pendencia.addMensagemErro("Existem quesitos que não foram preenchidos na proposta do programa.");
			}
		}
		
		
		addPendencia(pendencia);
	}

}
