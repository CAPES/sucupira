package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;

public class ExecutorCarregamentoConceito implements ExecutorCarregamento{
	
	@Inject
	private TrabalhoConclusaoDao dao;

	@Inject
	protected BoundRequestContext context;
	
	private DadosMigradosDto dados;
	
	private MigracaoPrograma migracao;
	
	public ExecutorCarregamentoConceito() {
	}
	
	public ExecutorCarregamentoConceito(DadosMigradosDto dados, MigracaoPrograma migracao) {
		this.dados = dados;
		this.migracao = migracao;
	}
	
	@Override
	public Boolean call() {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		try{
			
			context.associate(map);
			context.activate();
			
			if (ValidatorUtil.isNotEmpty(dados.getConceitos())){
				migracao.setConceitos(new HashMap<GrauAcademico,Curso>());
				
				List<Curso> allCursos = new ArrayList<>();
				allCursos.addAll(migracao.getProgramaOrigem().getCursos());
				allCursos.addAll(migracao.getProgramaDestino().getCursos());
				
				for (Curso c : allCursos){
					long idGrauEquivalente = MigracaoProgramaHelper.EQUIVALENCIA_GRAU_ACADEMICO.get(c.getGrauAcademico()).getId();
					if ((dados.getConceitos().containsKey(c.getGrauAcademico().getId()) && dados.getConceitos().get(c.getGrauAcademico().getId()).equals(c.getId())) 
							|| (dados.getConceitos().containsKey(idGrauEquivalente) && dados.getConceitos().get(idGrauEquivalente).equals(c.getId())))
						migracao.getConceitos().put(c.getGrauAcademico(), c);
				}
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
