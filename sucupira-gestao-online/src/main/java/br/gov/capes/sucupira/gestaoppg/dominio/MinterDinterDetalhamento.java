package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Municipio;

/**
 * Entidade responsável por manter os detalhes do projeto minter/dinter/turma fora de sede.
 * 
 * @author taeko
 *
 */
@Entity
@Table(name="MINTER_DINTER_DETALHAMENTO", schema="PPG_GESTAO")
public class MinterDinterDetalhamento implements PersistDBLog {

	/** Indica a chave primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_minter_dinter_detalhamento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_minter_dinter_detalhamento")
	private long id;
	
	/** Identificador do projeto minter/dinter/turma fora de sede cuja pessoa é coordenador */
	@OneToOne(fetch=FetchType.LAZY)
    @JoinColumn(name = "id_minter_dinter")
	private ProgramaMinterDinter minterDinter;
	
	/** Identificador da pessoa coordenador do projeto */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="id_municipio")
	private Municipio municipio;
	
	/** Número previsto de vagas do projeto na instituição receptora */
	@Column(name="NR_VAGA_PREVISTO")
	private Long numeroVagasPrevisto;
	
	/** Data de inicio do vínculo da pessoa como coordenador do projeto */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio_previsto")
	private Date inicioPrevisto;
	
	/** Data de fim do vínculo da pessoa como coordenador do projeto */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim_previsto")
	private Date fimPrevisto;
	
	/** Plano acadêmico do projeto */
	@Lob
	@Column(name="TX_PLANO_ACADEMICO",columnDefinition = "clob")
	private String planoAcademico;
	
	/** Infraestrutura do projeto na instituição receptora */
	@Lob
	@Column(name="TX_INFRAESTRUTURA_RECEPTORA",columnDefinition = "clob")
	private String infraestrutura;
	
	/** Cronograma das atividades do projeto */
	@Lob
	@Column(name="TX_CRONOGRAMA_ATIVIDADE",columnDefinition = "clob")
	private String cronograma;
	
	/** Identificador do usuário que realizou a última alteração no registro */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data/hora em que foi realizada a última alteração no registro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public MinterDinterDetalhamento() {
		this.municipio = new Municipio();
	}
	
	public MinterDinterDetalhamento(long id) {
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProgramaMinterDinter getMinterDinter() {
		return minterDinter;
	}

	public void setMinterDinter(ProgramaMinterDinter minterDinter) {
		this.minterDinter = minterDinter;
	}

	public Municipio getMunicipio() {
		return municipio;
	}

	public void setMunicipio(Municipio municipio) {
		this.municipio = municipio;
	}

	public Long getNumeroVagasPrevisto() {
		return numeroVagasPrevisto;
	}

	public void setNumeroVagasPrevisto(Long numeroVagasPrevisto) {
		this.numeroVagasPrevisto = numeroVagasPrevisto;
	}

	public Date getInicioPrevisto() {
		return inicioPrevisto;
	}

	public void setInicioPrevisto(Date inicioPrevisto) {
		this.inicioPrevisto = inicioPrevisto;
	}

	public Date getFimPrevisto() {
		return fimPrevisto;
	}

	public void setFimPrevisto(Date fimPrevisto) {
		this.fimPrevisto = fimPrevisto;
	}

	public String getPlanoAcademico() {
		return planoAcademico;
	}

	public void setPlanoAcademico(String planoAcademico) {
		this.planoAcademico = planoAcademico;
	}

	public String getInfraestrutura() {
		return infraestrutura;
	}

	public void setInfraestrutura(String infraestrutura) {
		this.infraestrutura = infraestrutura;
	}

	public String getCronograma() {
		return cronograma;
	}

	public void setCronograma(String cronograma) {
		this.cronograma = cronograma;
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
		MinterDinterDetalhamento other = (MinterDinterDetalhamento) obj;
		if (id != other.id)
			return false;
		return true;
	}

}
