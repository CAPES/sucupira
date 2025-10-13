package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;

public class ExecutorCarregamentoAreaConcentracao implements ExecutorCarregamento{
	
	@Inject
	private AreaConcentracaoProgramaDao dao;

	@Inject
	protected BoundRequestContext context;
	
	private DadosMigradosDto dados;
	
	private MigracaoPrograma migracao;
	
	public ExecutorCarregamentoAreaConcentracao() {
	}
	
	public ExecutorCarregamentoAreaConcentracao(DadosMigradosDto dados, MigracaoPrograma migracao) {
		this.dados = dados;
		this.migracao = migracao;
	}
	
	@Override
	public Boolean call() {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		try{
			
			context.associate(map);
			context.activate();
			if (ValidatorUtil.isNotEmpty(dados.getAreasConcentracao())){
				List<AreaConcentracaoPrograma> areas = this.dao.findByProgramaPeriodo(migracao.getProgramaOrigem().getId(), 
						migracao.getDataReferencia(), null);
				
				migracao.setAreasConcentracao(new ArrayList<AreaConcentracaoPrograma>());
				for (AreaConcentracaoPrograma area : areas)
					if (dados.getAreasConcentracao().containsKey(area.getId()))
						migracao.getAreasConcentracao().add(area);
			}
			return true;
		}finally{
			
			context.invalidate();
			context.deactivate();
			context.dissociate(map);
			
		}
	}
	
	public void setDados(DadosMigradosDto dados) {
		this.dados = dados;
	}
	
	public void setMigracao(MigracaoPrograma migracao) {
		this.migracao = migracao;
	}
}
