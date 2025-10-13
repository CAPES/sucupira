package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class RelatorioDiscenteBolsistaMBean extends SucupiraMBean<Discente> implements Serializable {
	
	@Inject
	BolsaServiceHelper bolsaServiceHelper;
	
	@Inject
	DiscenteDao discenteDao;

	@Inject
	ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	private int ano;
	private ProgramaInstituicaoEnsino progIes;
	
	private List<DadosBolsaDTO> listaBolsas;
	
	private HashMap<String, List<DadosBolsaDTO>> mapDadosBolsa;
	
	@PostConstruct
	public void iniciar() throws NegocioException, DAOException {
		ano = getParameterInt("ano");
		long idPrograma = getParameterLong("idPrograma");
		String nomeDiscente = getParameter("discente");
		long idSituacao = getParameterLong("idSituacao");
		long idNivel = getParameterLong("idNivel");
		long idIes = 0;
		
		progIes = programaInstituicaoEnsinoDao.findPrincipalProjetadoByPrograma(idPrograma);
		
		if(isModuloCoordenadorProgramaOrProReitor())
			if(getUsuarioLogado().getIes().getId() != progIes.getInstituicaoEnsino().getId())
				idIes = getUsuarioLogado().getIes().getId();
			
		List<DadosBolsaDTO> listaDadosBolsa = discenteDao.findDadosDiscente(idPrograma, ano, nomeDiscente, idSituacao, idNivel, idIes);
		
		listaBolsas = bolsaServiceHelper.recuperaDadosBolsasEmLote(listaDadosBolsa, ano);
		
		mapDadosBolsa = new HashMap<String, List<DadosBolsaDTO>>();
		
		mapDadosBolsa = montarMapa();
			
	}
	
	private HashMap<String, List<DadosBolsaDTO>> montarMapa(){
		HashMap<String, List<DadosBolsaDTO>> mapDadosBolsa = new HashMap<String, List<DadosBolsaDTO>>();
		
		for(DadosBolsaDTO bolsa : listaBolsas){
			if(!mapDadosBolsa.containsKey(bolsa.getInstituicaoEnsino()))
				mapDadosBolsa.put(bolsa.getInstituicaoEnsino(), new ArrayList<DadosBolsaDTO>());
			
			if(!mapDadosBolsa.get(bolsa.getInstituicaoEnsino()).contains(bolsa))
				mapDadosBolsa.get(bolsa.getInstituicaoEnsino()).add(bolsa);
				
		}
		
		return mapDadosBolsa;
		
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public List<DadosBolsaDTO> getListaBolsas() {
		return listaBolsas;
	}

	public void setListaBolsas(List<DadosBolsaDTO> listaBolsas) {
		this.listaBolsas = listaBolsas;
	}

	public ProgramaInstituicaoEnsino getProgIes() {
		return progIes;
	}

	public void setProgIes(ProgramaInstituicaoEnsino progIes) {
		this.progIes = progIes;
	}

	public HashMap<String, List<DadosBolsaDTO>> getMapDadosBolsa() {
		return mapDadosBolsa;
	}

	public void setMapDadosBolsa(HashMap<String, List<DadosBolsaDTO>> mapDadosBolsa) {
		this.mapDadosBolsa = mapDadosBolsa;
	}
}