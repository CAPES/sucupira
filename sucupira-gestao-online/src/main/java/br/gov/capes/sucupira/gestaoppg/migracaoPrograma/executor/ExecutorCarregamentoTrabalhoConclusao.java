package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;

public class ExecutorCarregamentoTrabalhoConclusao implements ExecutorCarregamento{
	
	@Inject
	private TrabalhoConclusaoDao dao;

	@Inject
	protected BoundRequestContext context;
	
	private DadosMigradosDto dados;
	
	private MigracaoPrograma migracao;
	
	public ExecutorCarregamentoTrabalhoConclusao() {
	}
	
	public ExecutorCarregamentoTrabalhoConclusao(DadosMigradosDto dados, MigracaoPrograma migracao) {
		this.dados = dados;
		this.migracao = migracao;
	}
	
	@Override
	public Boolean call() {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		try{
			
			context.associate(map);
			context.activate();
			
			if (ValidatorUtil.isNotEmpty(dados.getTrabalhosConclusao())){
				List<TrabalhoConclusao> trabalhos = dao.findByProgramaDataProducao(migracao.getProgramaOrigem().getId(), 
						migracao.getDataReferencia(), false, null);
				
				migracao.setTrabalhosConclusao(new ArrayList<TrabalhoConclusao>());
				for (TrabalhoConclusao trabalho : trabalhos)
					if (dados.getTrabalhosConclusao().containsKey(trabalho.getId()))
						migracao.getTrabalhosConclusao().add(trabalho);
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
