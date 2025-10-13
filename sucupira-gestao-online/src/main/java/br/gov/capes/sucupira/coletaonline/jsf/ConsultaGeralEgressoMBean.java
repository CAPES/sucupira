package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralEgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralTurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author Rafael Amorim
 *
 */
@SucupiraScoped
public class ConsultaGeralEgressoMBean extends SucupiraMBean<Egresso> {

	private final static String TRANSACAO = "coletaOnline_egresso_gerenciar";
	
	private final static String RELATORIOXLS = "xls";
	
	/** Representa uma lista de programas */
	private List<SelectItem> programas;

	private boolean checkAno;
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkNome;
	private boolean checkNivel;
	
	private Integer ano;
	private String nome;
    private Programa programa;
    private InstituicaoEnsino ies;
    private Long nivel;
    
    private List<Egresso> egressos;
    
    /** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	private Map<Long, String> mapIdNomeIes, mapIdNomePrograma;
	
	/** HashMap com o resultado das consultas referentes os Egressos */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Egresso>>> resultadoConsulta;
	
	@Inject
	private ConsultaGeralEgressoDao dao;
	
	@PostConstruct
	private void init() {
		
		checkAno = false;
		checkIes = false;
		checkPrograma = false;
		checkNome = false;
		checkNivel = false;
		
		ano = null;
		nome = "";
		programa = new Programa();
		ies = new InstituicaoEnsino();
		nivel = 0l;
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
    	
    	egressos = new ArrayList<Egresso>();
    	
    	setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	public void consultar() throws SQLException, IOException {
		
		checkTransacao(TRANSACAO);
		
		ListaMensagens lista = new ListaMensagens();
		
		if(!valitate())
			return;
		
		Long idInstConsulta = 0l;
		Long idProgConsulta = 0l;
		String nomeConsulta = "";
		Integer anoConsulta = 0;
		Long nivelConsulta = 0l;
    	
		if(checkIes)
			idInstConsulta = ies.getId();
		
		if(checkPrograma)
			idProgConsulta = programa.getId();
		
		if(checkAno)
			anoConsulta = ano;
		
		if(checkNome)
			nomeConsulta = nome;
		
		if(checkNivel)
			nivelConsulta = nivel;
		
		
		resultadoConsulta = dao.findEgressosConsultaGeral(idInstConsulta, idProgConsulta, anoConsulta, nomeConsulta, nivelConsulta, getLimitacaoConsulta());
    	
		if(resultadoConsulta.isEmpty()) {
			lista.addWarning(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
			lista.addWarning(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		}
		
		mapIdNomeIes = getDao(ConsultaGeralTurmaDao.class).preencherNomesIes(resultadoConsulta.keySet());
		
		List<Long> idsPrograma = new ArrayList<Long>();
		for(Long idIes : resultadoConsulta.keySet()){
			idsPrograma.addAll(resultadoConsulta.get(idIes).keySet());
		}
		
		mapIdNomePrograma = getDao(ConsultaGeralTurmaDao.class).preencherNomesPrograma(idsPrograma);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			gerarXLS();
		
	}
	
	private boolean valitate() {
		ListaMensagens lista = new ListaMensagens();
		
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Nome", lista);
		
		if(checkAno)
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		
		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(nivel, "Nível", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
    
    private void gerarXLS() throws IOException {
    	

    	List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Nome IES", "Sigla IES", "Nome Programa", "Código Programa", "Nome", "Nível", "Ano da Titulação"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<Egresso>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<Egresso>> mapaEgresso : resultConsulta.getValue().entrySet()){
				for (Egresso e : mapaEgresso.getValue()){
					linhas.add(new String[]{
							
							e.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getNmPessoa(),
							e.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino(),
							e.getProgramaInstituicaoEnsino().getPrograma().getNome(),
							e.getProgramaInstituicaoEnsino().getPrograma().getCodigo(),
							e.getPessoa().getNmPessoa(),
							e.getDiscente().getGrauAcademico().getDenominacao(),
							String.valueOf(e.getAno())
							
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
    	
    	return;
    }
    
    public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkIes = true;
		
		if(ies != null && ies.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Long getNivel() {
		return nivel;
	}

	public void setNivel(Long nivel) {
		this.nivel = nivel;
	}

	public List<Egresso> getEgressos() {
		return egressos;
	}

	public void setEgressos(List<Egresso> egressos) {
		this.egressos = egressos;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public Map<Long, String> getMapIdNomeIes() {
		return mapIdNomeIes;
	}

	public void setMapIdNomeIes(Map<Long, String> mapIdNomeIes) {
		this.mapIdNomeIes = mapIdNomeIes;
	}

	public Map<Long, String> getMapIdNomePrograma() {
		return mapIdNomePrograma;
	}

	public void setMapIdNomePrograma(Map<Long, String> mapIdNomePrograma) {
		this.mapIdNomePrograma = mapIdNomePrograma;
	}

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Egresso>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Egresso>>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}
	
	public List<SelectItem> getGrausDiscente(){
        List<GrauAcademico> niveis = new ArrayList<GrauAcademico>();
        niveis.add(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
        niveis.add(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
        niveis.add(new GrauAcademico(GrauAcademico.DOUTORADO));
        niveis.add(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL));
        return toSelectItens(niveis, "id", "descricao");
    }
	
}
