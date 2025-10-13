package br.gov.capes.sucupira.avaliacao.scheduler;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por verificar periodicamente se existem diligências que ultrapassaram os prazos máximos de resposta
 * @author Taeko Elias
 *
 */

@Startup
@Singleton
public class DiligenciaScheduler extends ProcessadorSucupira {

	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
		
	@Inject
    private BoundSessionContext sessionContext;
	
	@Schedule(hour="0", minute = "1", persistent=false)
	public void verificarPendenciaFinalizacao() throws Exception{
		
		sessionContext.associate(new HashMap<String, Object>());
		sessionContext.activate();
		
		try {
		
			Date prazoMaxDocumental = CalendarUtil.decrementarDias(ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_MAX_DIAS_DILIGENCIA_DOCUMENTAL));
			Date prazoMaxVisita = CalendarUtil.decrementarDias(ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_MAX_DIAS_DILIGENCIA_VISITA));
			
			List<SubDiligencia> diligencias = new ArrayList<SubDiligencia>();
			
			diligencias.addAll(getDao(DiligenciaDao.class).findDiligenciaEmProcessoByTipoPrazoMaximo(TipoSubDiligencia.DOCUMENTAL, CalendarUtil.descartarHoras(prazoMaxDocumental)));
			diligencias.addAll(getDao(DiligenciaDao.class).findDiligenciaEmProcessoByTipoPrazoMaximo(TipoSubDiligencia.VISITA, CalendarUtil.descartarHoras(prazoMaxVisita)));
				
			for (SubDiligencia sub : diligencias){
	
				PessoaFisica pessoa = getGenericDao().findByPrimaryKey(sub.getSituacaoSubDiligencia().getPessoa());
				
				if (ValidatorUtil.isNotEmpty(pessoa)){
					sub.getDiligencia().setJustificativa("O prazo de resposta da diligência expirou.");
					processadorSubDiligencia.atualizarSituacaoSubDiligencia(sub, TipoSituacaoSubDiligencia.PRAZO_DE_RESPOSTA_EXPIRADO, pessoa);
				}
	
			}
		} catch (Exception e) {	
			
			e.printStackTrace();
			throw new Exception(e);
			
		} finally {
            sessionContext.invalidate();
            sessionContext.deactivate();
        }
	}
	
}
