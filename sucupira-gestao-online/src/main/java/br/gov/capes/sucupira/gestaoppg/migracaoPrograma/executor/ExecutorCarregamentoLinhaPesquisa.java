package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;

public class ExecutorCarregamentoLinhaPesquisa implements ExecutorCarregamento{
	
	@Inject
	private LinhaPesquisaDao dao;

	@Inject
	protected BoundRequestContext context;
	
	private DadosMigradosDto dados;
	
	private MigracaoPrograma migracao;
	
	public ExecutorCarregamentoLinhaPesquisa() {
	}
	
	public ExecutorCarregamentoLinhaPesquisa(DadosMigradosDto dados, MigracaoPrograma migracao) {
		this.dados = dados;
		this.migracao = migracao;
	}
	
	@Override
	public Boolean call() {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		try{
			
			context.associate(map);
			context.activate();
			
			if (ValidatorUtil.isNotEmpty(dados.getLinhasPesquisa())){
				List<LinhaPesquisa> linhas = dao.findByProgramaPeriodo(migracao.getProgramaOrigem().getId(), 
						migracao.getDataReferencia(), null);
				
				migracao.setLinhasPesquisa(new ArrayList<LinhaPesquisa>());
				for (LinhaPesquisa linha : linhas)
					if (dados.getLinhasPesquisa().containsKey(linha.getId()))
						migracao.getLinhasPesquisa().add(linha);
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
