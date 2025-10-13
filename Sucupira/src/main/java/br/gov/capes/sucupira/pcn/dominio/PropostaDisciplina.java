package br.gov.capes.sucupira.pcn.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa uma disciplina da proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_disciplina", schema="ppg_pcn")
public class PropostaDisciplina implements PersistDBLog, ICloneable<PropostaDisciplina>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_disciplina", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_disciplina")
	private long id;
	
	/** Representa a proposta de cursos novos */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_curso")
	private PropostaCurso propostaCurso;
	
	/** Representa o nome de uma disciplina */
	@Column(name="nm_prop_disciplina")
	private String nome;
	
	/** Representa a ementa relacionado a disciplina */
	@Lob
	@Column(name="tx_ementa")
	private String ementa;
	
	/** Representa a quantidade de créditos referente a disciplina */
	@Column(name="qt_credito")
	private long creditos;
	
	/** Indica se é disciplina do tipo obrigatória */
	@Column(name="in_obrigatorio")
	private boolean obrigatorio;
	
	/** Representa a bibliografia referente a disciplina */
	@Lob
	@Column(name="tx_bibliografia")
	private String bibliografia;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa as propostas para área de concentração associadas a disciplina */
	@OneToMany(mappedBy = "propostaDisciplina")
	private List<PropostaAreaConcDisciplina> areasDisciplina;
	
	/** Representa as propostas para área de concentração associadas a discplina que foram
	 * removidas */
	@Transient
	private List<PropostaAreaConcDisciplina> areasDisciplinaRemovidas;
	
	@OneToMany(mappedBy = "propostaDisciplina")
	private List<PropostaDocenteDisciplina> docentesDiciplina;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		propostaCurso = new PropostaCurso();
		areasDisciplina = new ArrayList<PropostaAreaConcDisciplina>();
		areasDisciplinaRemovidas = new ArrayList<PropostaAreaConcDisciplina>();
	}

	public PropostaDisciplina clone(){
		PropostaDisciplina propDisciplina = CloneUtil.clone(this);
		
		propDisciplina.areasDisciplina = (List<PropostaAreaConcDisciplina>) CloneUtil.clone(this.areasDisciplina);
		propDisciplina.propostaCurso = CloneUtil.cloneCloneable(this.propostaCurso);
		
		return propDisciplina;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaCurso getPropostaCurso() {
		return propostaCurso;
	}

	public void setPropostaCurso(PropostaCurso propostaCurso) {
		this.propostaCurso = propostaCurso;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getEmenta() {
		return ementa;
	}

	public void setEmenta(String ementa) {
		this.ementa = ementa;
	}

	public long getCreditos() {
		return creditos;
	}

	public void setCreditos(long creditos) {
		this.creditos = creditos;
	}
	
	public long getCargaHoraria(){
		return creditos * propostaCurso.getQtdEquivalencia();
	}

	public boolean isObrigatorio() {
		return obrigatorio;
	}

	public void setObrigatorio(boolean obrigatorio) {
		this.obrigatorio = obrigatorio;
	}

	public String getBibliografia() {
		return bibliografia;
	}

	public void setBibliografia(String bibliografia) {
		this.bibliografia = bibliografia;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public List<PropostaAreaConcDisciplina> getAreasDisciplina() {
		return areasDisciplina;
	}

	public void setAreasDisciplina(List<PropostaAreaConcDisciplina> areasDisciplina) {
		this.areasDisciplina = areasDisciplina;
	}
	
	public List<PropostaAreaConcentracao> getAreas() {
		List<PropostaAreaConcentracao> areas = new ArrayList<PropostaAreaConcentracao>();
		if(!ValidatorUtil.isEmpty(areasDisciplina))
			for(PropostaAreaConcDisciplina areaDisciplina : areasDisciplina)
				areas.add(areaDisciplina.getAreaConcCurso().getPropostaArea());
		return areas;
	}

	public List<PropostaAreaConcDisciplina> getAreasDisciplinaRemovidas() {
		return areasDisciplinaRemovidas;
	}

	public void setAreasDisciplinaRemovidas(List<PropostaAreaConcDisciplina> areasDisciplinaRemovidas) {
		this.areasDisciplinaRemovidas = areasDisciplinaRemovidas;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PropostaDisciplina){
			if(this.getId() != 0)
				return ((PropostaDisciplina)obj).getId() == this.getId();
			else{
				try{
					return ((PropostaDisciplina)obj).getNome().equalsIgnoreCase(this.getNome()) &&
						((PropostaDisciplina)obj).getPropostaCurso().getId() == this.getPropostaCurso().getId();
				}catch (Exception e) {
					// TODO: handle exception
					return false;
				}
			}
		}
		return false;
	}

	public List<PropostaDocenteDisciplina> getDocentesDiciplina() {
		return docentesDiciplina;
	}

	public void setDocentesDiciplina(
			List<PropostaDocenteDisciplina> docentesDiciplina) {
		this.docentesDiciplina = docentesDiciplina;
	}

}
