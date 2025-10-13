package br.gov.capes.sucupira.lattes.negocio;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Callable;

import javax.ejb.Stateless;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.lattes.dominio.PessoaConsultaLattes;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ThreadSincronizacaoCurriculoLattes implements Callable<String>{
	
    private BoundSessionContext sessionContext;
	
	private ProcessadorSincronizacaoCurriculoLattes processadorCurriculoLattes;
	
	private List<ProgramaInstituicaoEnsino> programasIes;
	
	private List<PessoaConsultaLattes> pessoas;
	
	private PacoteAtualizacaoLattes pacote;
	
	@Override
	public String call(){
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		try {
			sessionContext.associate(map);
			sessionContext.activate();
			executar();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			sessionContext.invalidate();
			sessionContext.deactivate();
			sessionContext.dissociate(map);
		}
		
		return Thread.currentThread().getName();
	}
	
	private void executar() throws Exception{
		
		if (programasIes != null) {
			
			for(ProgramaInstituicaoEnsino programaIes : programasIes){
				processadorCurriculoLattes.atualizarCurriculosProgramaIes(programaIes, pacote);
				
				Thread.sleep((long)Math.random()*10);
			}
			
		} else if (pessoas != null) {
			
			processadorCurriculoLattes.atualizarCurriculosPessoas(pessoas, pacote);
				
		}
	}
	
	public void setProgramasIes(List<ProgramaInstituicaoEnsino> programasIes) {
		this.programasIes = programasIes;
	}
	
	public void setSessionContext(BoundSessionContext sessionContext) {
		this.sessionContext = sessionContext;
	}
	
	public void setProcessadorCurriculoLattes(ProcessadorSincronizacaoCurriculoLattes processadorCurriculoLattes) {
		this.processadorCurriculoLattes = processadorCurriculoLattes;
	}

	public void setPacote(PacoteAtualizacaoLattes pacote) {
		this.pacote = pacote;
	}

	public List<PessoaConsultaLattes> getPessoas() {
		return pessoas;
	}

	public void setPessoas(List<PessoaConsultaLattes> pessoas) {
		this.pessoas = pessoas;
	}

	
	
	
}