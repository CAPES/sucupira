package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.enterprise.event.Event;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.lang.RandomStringUtils;

import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoDadosPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.negocio.ProcessadorMigracaoPrograma;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@Named
@SessionScoped
public class ExecutorMigracaoDadosPrograma implements Serializable{

	private Map<String,StatusMigracaoDadosPrograma> executando;

	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@EJB 
	private ProcessadorMigracaoPrograma processador;
	
	@Inject
	private Event<StatusMigracaoDadosPrograma> event;
	
	@PostConstruct
	private void init(){
		executando = new HashMap<>();
	}
	
	public String iniciaMigracao(MigracaoPrograma migracao) throws Exception{
		
		StatusMigracaoDadosPrograma status = new StatusMigracaoDadosPrograma(migracao);
		
		if (executando.containsValue(status)){
			Iterator<Entry<String,StatusMigracaoDadosPrograma>> i = executando.entrySet().iterator();
			while(i.hasNext()){
				Entry<String,StatusMigracaoDadosPrograma> atual = i.next();
				if (atual.getValue().equals(status) && (atual.getValue().isConcluido() || !atual.getValue().getErro().containsValue(true)))
					return atual.getKey();
			}
		}
		
		String code = null;
		do{
			code = RandomStringUtils.randomAlphanumeric(5);
		} while (executando.containsKey(code));
		
		executando.put(code, status);
		
		processador.cadastraVerificacao(migracao, infoUsuario.getUsuario(), status);
		
		return code;
		
	}
	
	public StatusMigracaoDadosPrograma getStatus(String code){
		if (executando.containsKey(code))
			return executando.get(code);
		
		return null;
	}
	
	public List<String> getExecutando(){
		return (executando != null ? new ArrayList<String>(executando.keySet()) : new ArrayList<String>());
	}
}
