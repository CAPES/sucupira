package br.gov.capes.sucupira.gestaoppg.dominio;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

/** 
 * Entidade que representa os programas de pós-graduação das instituições de ensino
 * 
 * @author Igor Linnik
 * @author Mário Melo
 * 
 */
@Entity
@Table(name="programa_instituicao_ensino",schema="ppg_gestao")
public class ProgramaInstituicaoEnsino implements ProgramaInstituicaoEnsinoAdapter{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_PROGRAMA_INSTITUICAO_ENSINO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PROGRAMA_INSTITUICAO_ENSINO")
	private long id;

	/** Associa a entidade InstituicaoEnsino a entidade ProgramaInstituicaoEnsino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino instituicaoEnsino;

	/** Associa a entidade Programa a entidade ProgramaInstituicaoEnsino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA")
	private Programa programa;

	/** Associa a entidade EnderecoFisico a entidade ProgramaInstiuicaoEnsino */
	@NotFound(action = NotFoundAction.IGNORE)
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ENDERECO_FISICO")
	private EnderecoFisico enderecoFisico;
	
	/** Associa a entidade EnderecoURL a entidade ProgramaInstituicaoEnsino */
	@NotFound(action = NotFoundAction.IGNORE)
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ENDERECO_URL")
	private EnderecoURL enderecoURL;
	
	/** Associa a entidade CorrerioEletronico a entidade ProgramaInstituicaoEnsino */
	@NotFound(action = NotFoundAction.IGNORE)
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_correio_eletronico")
	private CorreioEletronico correioEletronico;
	
	/** Associa a entidade TipoFinalidadeEndereco a entidade ProgramaInstituicaoEnsino */
	@NotFound(action = NotFoundAction.IGNORE)
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco tipoFinalidadeEndereco;
	
	/** Indica a data de inclusão de um programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_programa_ies_periodo")
	private ProgramaIesPeriodo periodoAtual;
	
	/** Indica se é a Instituição de Ensino Principal */
	@Column(name="IN_IES_PRINCIPAL")
	private Boolean principal;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Coluna que armazena a latitude do programa, para georeferenciamento */
	@Column(name="nr_latitude")
	private Double nrLatitude;
	
	/** Coluna que armazena a longitude do programa, para georeferenciamento */
	@Column(name="nr_longitude")
	private Double nrLongitude;
	
	/** Associa uma coleção de ProgramaInstituicaoEnsinoTelefone a entidade ProgramaInstituicaoEnsino */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="programaInstituicaoEnsino")
	private List<ProgramaInstituicaoEnsinoTelefone> programaInstituicaoEnsinoTelefone;
	
	/** Coleção de períodos de associação entre uma IES e o programa. */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="programaInstituicaoEnsino")
	private List<ProgramaIesPeriodo> periodos;
	
	@Transient
	private List<ProgramaIesPeriodo> periodosRemovidos;
	
	/** Transient que associa o CoordenadorPrograma a entidade 
	 * ProgramaInstituicaoEnsino */
	@Transient
	private CoordenadorPrograma coordenadorPrograma;
	
	/** Transient que indica se está selecionado */
	@Transient
	private Boolean selecionado;
	
	/** Transient que associa o ProgramaInstituicaoEnsinoTelefone a entidade
	 * ProgramaInstituicaoEnsino */
	@Transient 
	private ProgramaInstituicaoEnsinoTelefone fax;
	
	/** Transient que associa uma coleção de ProgramaInstituicaoEnsinoTelefone
	 * a entidade ProgramaInstituicaoEnsino */
	@Transient
	private List<ProgramaInstituicaoEnsinoTelefone> programaInstituicaoEnsinoTelefoneRemovidos;
	
	/** Transient que representa um mapa de Discentes */
	@Transient
	private Map<Long,Discente> mapaDiscentes;
	
	/** Transient que representa um mapa de Particiantes Externos */
	@Transient
	private Map<Long,ParticipanteProgramaIes> mapaParticipantesExterno;
	
	/** Transient que representa um mapa de Docentes */
	@Transient
	private Map<Long,Docente> mapaDocentes;
	
	/** Transient que representa uma coleção de Discentes */
	@Transient
	private Collection<Discente> discentes;
	
	/** Transient que representa uma coleção de Docentes */
	@Transient
	private Collection<Docente> docentes;
	
	/** Transient que representa uma coleção de Participantes Externos */
	@Transient
	private Collection<ParticipanteProgramaIes> participantesExterno;
	
	/** Transient que representa um mapa de Participações em Outros Programas */
	@Transient
	private Map<String, String> mapaParticipacoesOutrosProgramas;
	
	public ProgramaInstituicaoEnsino(long id){
		this.id = id;
	}
	
	public ProgramaInstituicaoEnsino() {
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		enderecoURL = new EnderecoURL();
		enderecoFisico = new EnderecoFisico();
		correioEletronico = new CorreioEletronico();
	}
	
	public void inicializarVariaveis() {		
		coordenadorPrograma =  new CoordenadorPrograma();		
		selecionado = false;		
		fax = new ProgramaInstituicaoEnsinoTelefone();		
		programaInstituicaoEnsinoTelefoneRemovidos = new ArrayList<ProgramaInstituicaoEnsinoTelefone>();		
		mapaDiscentes = new HashMap<Long, Discente>();		
		mapaParticipantesExterno = new HashMap<Long,ParticipanteProgramaIes>();		
		mapaDocentes = new HashMap<Long,Docente>();		
		discentes = new ArrayList<Discente>();		
		docentes = new ArrayList<Docente>();
		participantesExterno = new ArrayList<ParticipanteProgramaIes>();		
		mapaParticipacoesOutrosProgramas = new HashMap<String, String>();
		instituicaoEnsino = new InstituicaoEnsino();
	}

	/**
	 * Método que indica se o programaIes está com período de vigência ativo.
	 */
	public boolean isVigente(){
		if(periodoAtual.getDataInclusao().before(new Date()) && periodoAtual.getDataExclusao() == null)
			return true;
		if(periodoAtual.getDataInclusao().before(new Date()) && periodoAtual.getDataExclusao().after(new Date()))
			return true;
		if(periodoAtual.getDataInclusao().after(new Date()) || (periodoAtual.getDataExclusao().before(new Date())))
			return false;
		
		return true;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}
	
	public String getLogradouro() {
		return enderecoFisico.getDsLogradouro();
	}

	public void setLogradouro(String logradouro) {
		enderecoFisico.setDsLogradouro(logradouro);
	}
	
	public String getEndereco(){
		return getLogradouro() + getComplemento();
	}

	public String getBairro() {
		return enderecoFisico.getNmBairro();
	}

	public void setBairro(String bairro) {
		enderecoFisico.setNmBairro(bairro);
	}
	
	

	public String getCep() {
		return enderecoFisico.getNrCep();
	}

	public void setCep(String cep) {
		enderecoFisico.setNrCep(cep);
	}	

	public String getUrl() {
		if(enderecoURL != null)
			return enderecoURL.getDsUrl();
		return null;
	}

	public void setUrl(String url) {
		if(enderecoURL == null)
			enderecoURL = new EnderecoURL();
		enderecoURL.setDsUrl(url);
	}

	public Municipio getMunicipio() {
		return enderecoFisico.getMunicipio();
	}

	public void setMunicipio(Municipio municipio) {
		enderecoFisico.setMunicipio(municipio);
	}

	public Programa getPrograma() {
		return (Programa) programa;
	}

	public void setPrograma(ProgramaAdapter programa) {
		this.programa = (Programa) programa;
	}
	
	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<ProgramaInstituicaoEnsinoTelefone> getProgramaInstituicaoEnsinoTelefone() {
		return programaInstituicaoEnsinoTelefone;
	}

	public void setProgramaInstituicaoEnsinoTelefone(List<ProgramaInstituicaoEnsinoTelefone> programaInstituicaoEnsinoTelefone) {
		this.programaInstituicaoEnsinoTelefone = programaInstituicaoEnsinoTelefone;
	}
	
	public String getComplemento() {
		if(enderecoFisico.getDsComplemento() == null)
			return "";
		else
			return enderecoFisico.getDsComplemento();
	}

	public void setComplemento(String complemento) {
		enderecoFisico.setDsComplemento(complemento);
	}
	
	public String getDescricao(){
		return getPrograma().getCodigo() + " - "+getPrograma().getNome() + " ("+instituicaoEnsino.getSgInstituicaoEnsino()+")";
	}

	public CoordenadorPrograma getCoordenadorPrograma() {
		return coordenadorPrograma;
	}

	public void setCoordenadorPrograma(CoordenadorPrograma coordenadorPrograma) {
		this.coordenadorPrograma = coordenadorPrograma;
	}
	
	public String getNumero() {
		return enderecoFisico.getDsNumeroEndereco();
	}
	public void  setNumero(String n) {
		enderecoFisico.setDsNumeroEndereco(n);
	}

	public EnderecoFisico getEnderecoFisico() {
		return enderecoFisico;
	}

	public void setEnderecoFisico(EnderecoFisico enderecoFisico) {
		this.enderecoFisico = enderecoFisico;
	}

	public EnderecoURL getEnderecoURL() {
		return enderecoURL;
	}

	public void setEnderecoURL(EnderecoURL enderecoURL) {
		this.enderecoURL = enderecoURL;
	}

	public Boolean getSelecionado() {
		return selecionado;
	}

	public void setSelecionado(Boolean selecionado) {
		this.selecionado = selecionado;
	}

//	public Date getDataInclusao() {
//		return periodoAtual.getDataInclusao();
//	}
//
//	public Date getDataExclusao() {
//		return periodoAtual.getDataExclusao();
//	}

	public Boolean getPrincipal() {
		return principal;
	}

	public void setPrincipal(Boolean principal) {
		this.principal = principal;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ProgramaInstituicaoEnsino){
			if(this.getId() != 0)
				return ((ProgramaInstituicaoEnsino)obj).getId() == this.getId();
		}
		return false;
	}

	public ProgramaInstituicaoEnsinoTelefone getFax() {
		return fax;
	}

	public void setFax(ProgramaInstituicaoEnsinoTelefone fax) {
		this.fax = fax;
	}

	public Map<Long, Discente> getMapaDiscentes() {
		return mapaDiscentes;
	}

	public void setMapaDiscentes(Map<Long, Discente> mapaDiscentes) {
		this.mapaDiscentes = mapaDiscentes;
	}
	
	public Collection<Discente> getDiscentesMapa() {
		return mapaDiscentes.values();
	}
	
	public Collection<Docente> getDocentesMapa() {
		return mapaDocentes.values();
	}
	
	public Collection<ParticipanteProgramaIes> getParticipantesExternoMapa() {
		return mapaParticipantesExterno.values();
	}

	public Map<Long, Docente> getMapaDocentes() {
		return mapaDocentes;
	}

	public void setMapaDocentes(Map<Long, Docente> mapaDocentes) {
		this.mapaDocentes = mapaDocentes;
	}

	public Map<Long, ParticipanteProgramaIes> getMapaParticipantesExterno() {
		return mapaParticipantesExterno;
	}

	public void setMapaParticipantesExterno(
			Map<Long, ParticipanteProgramaIes> mapaParticipantesExterno) {
		this.mapaParticipantesExterno = mapaParticipantesExterno;
	}

	public Collection<Discente> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(Collection<Discente> discentes) {
		this.discentes = discentes;
	}

	public Collection<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(Collection<Docente> docentes) {
		this.docentes = docentes;
	}

	public Collection<ParticipanteProgramaIes> getParticipantesExterno() {
		return participantesExterno;
	}

	public void setParticipantesExterno(
			Collection<ParticipanteProgramaIes> participantesExterno) {
		this.participantesExterno = participantesExterno;
	}
	
	public Integer  getTotalDiscentes() {
		return discentes.size();
	}
	
	public Integer  getTotalDocentes() {
		return docentes.size();
	}
	
	public Integer  getTotalParticipantes() {
		return participantesExterno.size();
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Map<String, String> getMapaParticipacoesOutrosProgramas() {
		return mapaParticipacoesOutrosProgramas;
	}

	public void setMapaParticipacoesOutrosProgramas(
			Map<String, String> mapaParticipacoesOutrosProgramas) {
		this.mapaParticipacoesOutrosProgramas = mapaParticipacoesOutrosProgramas;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public CorreioEletronico getCorreioEletronico() {
		return correioEletronico;
	}

	public void setCorreioEletronico(CorreioEletronico correioEletronico) {
		this.correioEletronico = correioEletronico;
	}

	public TipoFinalidadeEndereco getTipoFinalidadeEndereco() {
		return tipoFinalidadeEndereco;
	}

	public void setTipoFinalidadeEndereco(
			TipoFinalidadeEndereco tipoFinalidadeEndereco) {
		this.tipoFinalidadeEndereco = tipoFinalidadeEndereco;
	}

	public List<ProgramaInstituicaoEnsinoTelefone> getProgramaInstituicaoEnsinoTelefoneRemovidos() {
		return programaInstituicaoEnsinoTelefoneRemovidos;
	}

	public void setProgramaInstituicaoEnsinoTelefoneRemovidos(
			List<ProgramaInstituicaoEnsinoTelefone> programaInstituicaoEnsinoTelefoneRemovidos) {
		this.programaInstituicaoEnsinoTelefoneRemovidos = programaInstituicaoEnsinoTelefoneRemovidos;
	}

	public Double getNrLatitude() {
		return nrLatitude;
	}

	public void setNrLatitude(Double nrLatitude) {
		this.nrLatitude = nrLatitude;
	}

	public Double getNrLongitude() {
		return nrLongitude;
	}

	public void setNrLongitude(Double nrLongitude) {
		this.nrLongitude = nrLongitude;
	}

	public ProgramaIesPeriodo getPeriodoAtual() {
		return periodoAtual;
	}

	public void setPeriodoAtual(ProgramaIesPeriodo periodoAtual) {
		this.periodoAtual = periodoAtual;
	}

	public List<ProgramaIesPeriodo> getPeriodos() {
		return periodos;
	}

	public void setPeriodos(List<ProgramaIesPeriodo> periodos) {
		this.periodos = periodos;
	}

	public List<ProgramaIesPeriodo> getPeriodosRemovidos() {
		return periodosRemovidos;
	}

	public void setPeriodosRemovidos(List<ProgramaIesPeriodo> periodosRemovidos) {
		this.periodosRemovidos = periodosRemovidos;
	}

}
