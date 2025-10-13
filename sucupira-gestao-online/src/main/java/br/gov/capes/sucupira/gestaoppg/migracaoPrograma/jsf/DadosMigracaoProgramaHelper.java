package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;

@Named
@SessionScoped
public class DadosMigracaoProgramaHelper implements Serializable {
	
	private Logger log = LoggerFactory.getLogger(DadosMigracaoProgramaHelper.class);
	
	enum EReferenciaMigracao {
		ORIGEM,DESTINO
	}
	
	@Inject
	private MigracaoProgramaDao dao;
	
	private List<Programa> programasOrigem;
	
	private List<Programa> programasDestino;
	
	private Map<Programa, List<DadosMigradosDto>> dadosMigracaoPorPrograma;
	
	private long timestamp;
	
	@PostConstruct
	private void init(){
		log.info("init");
		
		List<MigracaoPrograma> migracoes = dao.findAllProjetada();
		processaMigracoes(migracoes);
		timestamp = System.currentTimeMillis();
	}
	
	private void processaMigracoes(List<MigracaoPrograma> migracoes){
		programasOrigem = new ArrayList<>();
		programasDestino = new ArrayList<>();
		dadosMigracaoPorPrograma = new HashMap<>();
		for (MigracaoPrograma m : migracoes) {
			programasOrigem.add(m.getProgramaOrigem());
			programasDestino.add(m.getProgramaDestino());
			
			if (!dadosMigracaoPorPrograma.containsKey(m.getProgramaOrigem())) {
				dadosMigracaoPorPrograma.put(m.getProgramaOrigem(), new ArrayList<DadosMigradosDto>());
			}
			
			if (!dadosMigracaoPorPrograma.containsKey(m.getProgramaDestino())) {
				dadosMigracaoPorPrograma.put(m.getProgramaDestino(), new ArrayList<DadosMigradosDto>());
			}
			
			DadosMigradosDto dados;
			try {
				dados = MigracaoProgramaHelper.StringToDadosMigracaoDto(m.getDetalheMigracao());
				dadosMigracaoPorPrograma.get(m.getProgramaOrigem()).add(dados);
				dadosMigracaoPorPrograma.get(m.getProgramaDestino()).add(dados);
			} catch (NegocioException e) {
				log.error("Erro de parser dos dados da migração",e);
			}
			
		}
	}
	
	private void validaERecarregaDados() {
		
		long tempoDecorridoEmMinutos = (System.currentTimeMillis() - timestamp) / 1000 / 60;
		log.info("validaERecarregaDados: "+tempoDecorridoEmMinutos);
		
		if (tempoDecorridoEmMinutos >= 5) {
			init();
		}
	}
	
	public List<MigracaoPrograma> getMigracaoByPrograma(Programa programa){
		List<MigracaoPrograma> migracoes = new ArrayList<>();
		
		if (MigracaoProgramaHelper.isOrigemMigracao(programa))
			migracoes.addAll(MigracaoProgramaHelper.getMigracoesDestino(programa));
		
		if (MigracaoProgramaHelper.isDestinoMigracao(programa))
			migracoes.addAll(MigracaoProgramaHelper.getMigracoesOrigem(programa));
		
		return migracoes;
	}
	
	public List<MigracaoPrograma> getMigracaoByProgramaView(Programa programa) {
		List<MigracaoPrograma> migracoes = new ArrayList<>();
		
		if (MigracaoProgramaHelper.isOrigemMigracao(programa))
			migracoes.addAll(MigracaoProgramaHelper.getMigracoesOrigemView(programa));
		
		if (MigracaoProgramaHelper.isDestinoMigracao(programa))
			migracoes.addAll(MigracaoProgramaHelper.getMigracoesDestinoView(programa));
		
		return migracoes;
	}
	
	/**
	 * Recupera as migrações cujo programa seja o destino
	 * @param programa
	 * @return
	 */
	public List<MigracaoPrograma> getMigracaoOrigemByPrograma(Programa programa){
		List<MigracaoPrograma> migracoes = new ArrayList<>();

		if (MigracaoProgramaHelper.isDestinoMigracao(programa))
			migracoes.addAll(MigracaoProgramaHelper.getMigracoesOrigem(programa));
		
		return migracoes;
	}
	
	/**
	 * Recupera as migrações cujo programa seja a origem
	 * @param programa
	 * @return
	 */
	public List<MigracaoPrograma> getMigracaoDestinoByPrograma(Programa programa){
		List<MigracaoPrograma> migracoes = new ArrayList<>();
		
		if (MigracaoProgramaHelper.isOrigemMigracao(programa))
			migracoes.addAll(MigracaoProgramaHelper.getMigracoesDestino(programa));
		
		return migracoes;
	}
	
	public List<MigracaoPrograma> getMigracaoByEntidadePrograma(PersistDB obj, Programa programa) throws NegocioException{
		
		List<MigracaoPrograma> migracoes = getMigracaoByPrograma(programa);
		
		List<MigracaoPrograma> resultado = new ArrayList<>();
		if (ValidatorUtil.isNotEmpty(migracoes)){
			for (MigracaoPrograma migracao : migracoes){
				DadosMigradosDto dados = MigracaoProgramaHelper.StringToDadosMigracaoDto(migracao.getDetalheMigracao());
				if (isObjetoOrigem(dados, obj) || isObjetoDestino(dados, obj))
					resultado.add(migracao);
			}
		}
		return resultado;
	}
	
	public boolean isEntidadeMigracao(PersistDB obj, Programa programa) throws NegocioException{
		validaERecarregaDados();
		
		if (!dadosMigracaoPorPrograma.containsKey(programa))
			return false;
		
		List<DadosMigradosDto> dados = dadosMigracaoPorPrograma.get(programa);
		for (DadosMigradosDto dado : dados) {
			if (isObjetoOrigem(dado, obj) || isObjetoDestino(dado, obj)) {
				return true;
			}
		}
		return false;
	}
	
	private boolean isObjetoOrigem(DadosMigradosDto dados, PersistDB obj){
		return ValidatorUtil.isNotEmpty(dados.getDadosByClasse(obj.getClass())) 
				&& dados.getDadosByClasse(obj.getClass()).containsKey(obj.getId());
	}
	
	private boolean isObjetoDestino(DadosMigradosDto dados, PersistDB obj){
		return ValidatorUtil.isNotEmpty(dados.getDadosByClasse(obj.getClass())) 
				&& dados.getDadosByClasse(obj.getClass()).containsValue(obj.getId());
	}
	
	public boolean isProgramaMigracao(Programa programa){
		validaERecarregaDados();
		
		return programasOrigem.contains(programa) || programasDestino.contains(programa);
	}

}
