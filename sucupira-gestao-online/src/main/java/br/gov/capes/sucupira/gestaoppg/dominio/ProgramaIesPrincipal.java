package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="programa_ies_principal",schema="ppg_gestao")
public class ProgramaIesPrincipal implements PersistDBLog{

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_PROGRAMA_IES_PRINCIPAL", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_programa_ies_principal")
	private long id;
	
	
	 /**
     * Representa a associação entre o Pos-Doc e a entidade {@link ProgramaInstituicaoEnsino}.
     */
   
	@ManyToOne
    @JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_inicio")
	private Date dataInclusao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_fim")
	private Date dataExclusao;
	
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Transient
	private String codigoPrograma;

	@Transient
	private String nomePrograma;
	
	@Transient 
	private String nmAreaAvaliacao;
	
	@Transient
	private String nmGrandeArea;
	
	@Transient
	private String nmProgramaModalidade;
	
	@Transient
	private String nmModalidadeEnsino;
	
	@Transient 
	private String cdIES;
	
	@Transient
	private String nmIES;
	
	@Transient
	private String sgIES;
	
	@Transient
	private String sgUF;
	
	@Transient
	private long idPrograma;
	
	

	public ProgramaIesPrincipal(){
		
	}
	
	public ProgramaIesPrincipal(long id, ProgramaInstituicaoEnsino programaInstituicaoEnsino, Date dataInclusao,
			Date dataExclusao) {
		super();
		this.id = id;
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
		this.dataInclusao = dataInclusao;
		this.dataExclusao = dataExclusao;
	}

	public long getId() {
		return id;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ProgramaIesPrincipal other = (ProgramaIesPrincipal) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}

	public Date getDataInclusao() {
		return dataInclusao;
	}
		
	public void setDataInclusao(Date dataInclusao) {
		this.dataInclusao = dataInclusao;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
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
	
	
	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getNmAreaAvaliacao() {
		return nmAreaAvaliacao;
	}

	public void setNmAreaAvaliacao(String nmAreaAvaliacao) {
		this.nmAreaAvaliacao = nmAreaAvaliacao;
	}

	public String getNmGrandeArea() {
		return nmGrandeArea;
	}

	public void setNmGrandeArea(String nmGrandeArea) {
		this.nmGrandeArea = nmGrandeArea;
	}

	public String getNmProgramaModalidade() {
		return nmProgramaModalidade;
	}

	public void setNmProgramaModalidade(String nmProgramaModalidade) {
		this.nmProgramaModalidade = nmProgramaModalidade;
	}

	public String getNmModalidadeEnsino() {
		return nmModalidadeEnsino;
	}

	public void setNmModalidadeEnsino(String nmModalidadeEnsino) {
		this.nmModalidadeEnsino = nmModalidadeEnsino;
	}

	public String getCdIES() {
		return cdIES;
	}

	public void setCdIES(String cdIES) {
		this.cdIES = cdIES;
	}

	public String getNmIES() {
		return nmIES;
	}

	public void setNmIES(String nmIES) {
		this.nmIES = nmIES;
	}

	public String getSgIES() {
		return sgIES;
	}

	public void setSgIES(String sgIES) {
		this.sgIES = sgIES;
	}

	public String getSgUF() {
		return sgUF;
	}

	public void setSgUF(String sgUF) {
		this.sgUF = sgUF;
	}
	
	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}
	
}
