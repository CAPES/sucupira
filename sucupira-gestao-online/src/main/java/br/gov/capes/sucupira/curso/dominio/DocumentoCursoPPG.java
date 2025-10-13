package br.gov.capes.sucupira.curso.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa os documentos associados aos cursos na manutenção de programas 
 * 
 * @author Rebecca Sousa
 *
 */

@Entity
@Table(name = "DOCUMENTO_CURSO_PPG" , schema = "CURSO")
public class DocumentoCursoPPG implements PersistDBLog, EntidadeArquivo {

	private static final long serialVersionUID = 1L;

	public static final long TAMANHO_MAXIMO = 5242880;

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "CURSO.SQ_DOCUMENTO_CURSO_PPG", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "ID_DOCUMENTO_CURSO_PPG")
	private long id;
	
	@Column(name = "ID_DOCUMENTO")
	private long idDocumento;
	
	@Column(name = "ID_CURSO")
	private long idCurso;
	
	@Column(name = "DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name = "DH_ULTIMA_ALTERACAO" )
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@Transient
	private Arquivo arquivo;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	@Override
	public Long getLimiteArquivo() {
		return TAMANHO_MAXIMO;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		
	}

	public long getIdCurso() {
		return idCurso;
	}

	public void setIdCurso(long idCurso) {
		this.idCurso = idCurso;
	}
	
}
