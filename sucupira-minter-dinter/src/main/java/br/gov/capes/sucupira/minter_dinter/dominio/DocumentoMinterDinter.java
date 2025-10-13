package br.gov.capes.sucupira.minter_dinter.dominio;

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
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.TipoDocumento;

/**
 * Representa o as informações de documento associado ao Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Entity
@Table(name = "DOCUMENTO_MINTER_DINTER" , schema = "PPG_MINTER_DINTER")
public class DocumentoMinterDinter implements PersistDBLog,EntidadeArquivo {

	public static final long TAMANHO_MAXIMO = 5242880;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_MINTER_DINTER.SQ_DOCUMENTO_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_DOCUMENTO_MINTER_DINTER")
	private long id;
	
	/** Identificador de documento */
	@Column(name = "ID_DOCUMENTO" , nullable = false)
	private long idDocumento;
	
	/** Representa uma proposta Minter/Dinter */
	@ManyToOne
	@JoinColumn(name = "ID_PROPOSTA_MINTER_DINTER" , nullable = false)
	private PropostaMinterDinter proposta;
	
	/** Data e hora da última alteração */
	@Column(name = "DH_ULTIMA_ALTERACAO" )
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "DS_USUARIO_ULTIMA_ALTERACAO") 
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o arquivo em anexo */
	@Transient
	private Arquivo arquivo;
	
	/** Indica a modificação de documento */
	@Transient
	private boolean modificar;
	
	/** Indica a exibição de informações de documento */
	@Transient
	private boolean exibir;
	
	@Transient
	private TipoDocumento tipoDocumento;
	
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

	public PropostaMinterDinter getProposta() {
		return proposta;
	}

	public void setProposta(PropostaMinterDinter proposta) {
		this.proposta = proposta;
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

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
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
		DocumentoMinterDinter other = (DocumentoMinterDinter) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public boolean isModificar() {
		return modificar;
	}

	public void setModificar(boolean modificar) {
		this.modificar = modificar;
	}

	public boolean isExibir() {
		return exibir;
	}

	public void setExibir(boolean exibir) {
		this.exibir = exibir;
	}

	@Override
	public Long getLimiteArquivo() {
		return TAMANHO_MAXIMO;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		
	}

	public TipoDocumento getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(TipoDocumento tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}
	
}
