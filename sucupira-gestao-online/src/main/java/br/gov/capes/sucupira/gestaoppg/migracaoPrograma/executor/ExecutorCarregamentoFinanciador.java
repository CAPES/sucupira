package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;

public class ExecutorCarregamentoFinanciador implements ExecutorCarregamento{
	
	@Inject
	private ProgramaFinanciadorDao dao;

	@Inject
	protected BoundRequestContext context;
	
	private DadosMigradosDto dados;
	
	private MigracaoPrograma migracao;
	
	public ExecutorCarregamentoFinanciador() {
	}
	
	public ExecutorCarregamentoFinanciador(DadosMigradosDto dados, MigracaoPrograma migracao) {
		this.dados = dados;
		this.migracao = migracao;
	}
	
	@Override
	public Boolean call() {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		try{
			
			context.associate(map);
			context.activate();
			if (ValidatorUtil.isNotEmpty(dados.getFinanciadores())){
				List<ProgramaFinanciador> financiadores = dao.findByProgramaPeriodo(migracao.getProgramaOrigem().getId(), 
						migracao.getDataReferencia(), null);
				
				migracao.setFinanciadores(new ArrayList<ProgramaFinanciador>());
				for (ProgramaFinanciador financiador : financiadores)
					if (dados.getFinanciadores().containsKey(financiador.getId()))
						migracao.getFinanciadores().add(financiador);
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
