package br.gov.capes.sucupira.avaliacao.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa um documento anexado a uma diligência
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="diligencia_documento", schema="ppg_avaliacao")
public class DiligenciaDocumento implements PersistDBLog, EntidadeArquivo {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_diligencia_documento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_diligencia_documento")
	private long id;
	
	/** Representa a sub diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_sub_diligencia")
	private SubDiligencia subDiligencia;
	
	/** Identificador do documento */
	@Column(name="id_documento")
	private long idDocumento;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora que realizou a última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Column(name="in_relatorio_visita")
	private boolean relatorioVisita;
	
	/** Transient que associa os arquivos */
	@Transient
	private Arquivo documento;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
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

	public boolean isRelatorioVisita() {
		return relatorioVisita;
	}

	public void setRelatorioVisita(boolean relatorioVisita) {
		this.relatorioVisita = relatorioVisita;
	}

	@Override
	public Arquivo getArquivo() {
		return documento;
	}

	@Override
	public void setArquivo(Arquivo a) {
		this.documento = a;
	}

	@Override
	public Long getLimiteArquivo() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		
	}
	
}