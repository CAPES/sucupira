package br.gov.capes.sucupira.avaliacao.scheduler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.ejb.EJB;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.davi.DaviService;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.ModeloAnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dao.AnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.dominio.ResultadoAnaliseFicha;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;

/**
 * Responsável por verificar periodicamente se existe analise de ficha ainda não importada
 * 
 * @author Jean Guerethes
 */

@Startup
@Singleton
public class DaviScheduler extends ProcessadorScheduler {

	private final Logger log = LoggerFactory.getLogger(getClass());
	
	@EJB
	private ProcessadorSolicitacaoAnaliseFicha processador;

	@Inject
	private AnaliseFichaDao dao;
	
	@Inject
    private BoundSessionContext sessionContext;
	
	@Inject
	private ModeloAnaliseFichaDao modeloAnaliseDao;
	
	@Schedule(second = "0", minute = "*/2", hour = "*", persistent = false)
	public void verificarPendenciaFinalizacao() throws Exception {
		sessionContext.associate(new HashMap<String, Object>());
		sessionContext.activate();

		try {
			if( !verificarPermissaoProcessamentoServidor(ParametroHelper.getInstance().getParametro(ParametrosGerais.SERVIDOR_ENVIO_EMAIL_NOTIFICACAO_CURSO)) )
				return;
			
			List<ModeloAnaliseFicha> modelosAtivos = modeloAnaliseDao.findAtivosProjetado();
			if (modelosAtivos == null || modelosAtivos.isEmpty())
				return;
			
			
			Set<Long> tiposAtivos = new TreeSet<>();
			for (ModeloAnaliseFicha modeloAtivo : modelosAtivos) {
				tiposAtivos.add(modeloAtivo.getTipoAnaliseId());
			}
			
			List<ResultadoAnaliseFicha> resultadoAnaliseFichas = dao.findAllResultadoAnaliseNaoAtualizadosByTipoAnaliseId(tiposAtivos);
			
			if (resultadoAnaliseFichas == null || resultadoAnaliseFichas.isEmpty())
				return;
			
			DaviService service = BeanUtil.getBean(DaviService.class);
			for (ResultadoAnaliseFicha resultadoAnaliseFicha : resultadoAnaliseFichas) {
				
				Long tipoModeloAnalise = resultadoAnaliseFicha.getTipoModeloAnalise() != null && resultadoAnaliseFicha.getTipoModeloAnalise() != 0 
						? resultadoAnaliseFicha.getTipoModeloAnalise() : null;
				
				List<Map<String, Object>> list = service.getDadosAnalise(resultadoAnaliseFicha.getSolicitaoAnaliseFicha().getNumeroSolicitacaoDavi(), 
						resultadoAnaliseFicha.getTipoAnalise(), tipoModeloAnalise);
				
				if ( list == null || list.isEmpty() || list.size() > 1)
					continue;
				
				Map<String, Object> map = list.get(0);
				
				resultadoAnaliseFicha.setResultadoAnalise( (String) map.get("resultadoAnalise") );
				resultadoAnaliseFicha.setQuantidadeOcorrencia( Long.valueOf((int) map.get("ocorrencias")) );
				
				processador.atualizarProcessamento(resultadoAnaliseFicha);
				
			}
		} catch (Exception e) {	
			log.error("Erro ao recuperar dados de análise no DAVi",e);
		} finally {
            sessionContext.invalidate();
            sessionContext.deactivate();
        }
	}
	
}