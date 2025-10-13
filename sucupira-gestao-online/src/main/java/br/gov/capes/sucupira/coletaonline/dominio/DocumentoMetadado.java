package br.gov.capes.sucupira.coletaonline.dominio;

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

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * 
 * Entidade que representa um documento que é anexado aos metadados de um programa
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="documento_metadado", schema="ppg_online")
public class DocumentoMetadado implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_documento_metadado", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_documento_metadado")
	private long id;
	
	/** Programa em que o arquivo está relacionado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Representa o documento */
	@Column(name="id_documento")
	private long idDocumento;
	
	/** Data e hora do cadastro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dhCadastro;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Column(name="id_periodo_avaliacao")
	private Long periodoAvaliacao;
	
	/** Transient que representa um documento */
	@Transient
	private Arquivo arquivo;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	
	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public Date getDhCadastro() {
		return dhCadastro;
	}

	public void setDhCadastro(Date dhCadastro) {
		this.dhCadastro = dhCadastro;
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

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public Long getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(Long periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	
	
}