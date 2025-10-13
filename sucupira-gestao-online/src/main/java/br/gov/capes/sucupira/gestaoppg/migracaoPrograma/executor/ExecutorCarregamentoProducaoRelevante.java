package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;

public class ExecutorCarregamentoProducaoRelevante implements ExecutorCarregamento{
	
	@Inject
	private ProducaoRelevanteDao dao;

	@Inject
	protected BoundRequestContext context;
	
	private DadosMigradosDto dados;
	
	private MigracaoPrograma migracao;
	
	public ExecutorCarregamentoProducaoRelevante() {
	}
	
	public ExecutorCarregamentoProducaoRelevante(DadosMigradosDto dados, MigracaoPrograma migracao) {
		this.dados = dados;
		this.migracao = migracao;
	}
	
	@Override
	public Boolean call() {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		try{
			
			context.associate(map);
			context.activate();
			
			if (ValidatorUtil.isNotEmpty(dados.getProducoesRelevantes())){
				List<ProducaoRelevante> producoes = dao.findByProgramaDataProducao(migracao.getProgramaOrigem().getId(), 
						migracao.getDataReferencia(), null);
				
				migracao.setProducoesRelevantes(new ArrayList<ProducaoRelevante>());
				for (ProducaoRelevante producao : producoes)
					if (dados.getProducoesRelevantes().containsKey(producao.getId()))
						migracao.getProducoesRelevantes().add(producao);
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
