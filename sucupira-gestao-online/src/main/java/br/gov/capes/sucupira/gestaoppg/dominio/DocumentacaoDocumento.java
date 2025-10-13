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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.TipoDocumento;

/**
 * Entidade responsável por armazenar as associações entre os detalhes da documentação com o anexo em si.
 * 
 * @author taeko
 *
 */

@Entity
@Table(schema="PPG_GESTAO",name="DOCUMENTACAO_DOCUMENTO")
public class DocumentacaoDocumento implements PersistDBLog,EntidadeArquivo {

	public static final long LIMITE_TAMANHO_ARQUIVO = 5242880;
	
	/** Identificador da entidade */
	@Id
	@Column(name="ID_DOCUMENTACAO_DOCUMENTO")
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_GESTAO.SQ_DOCUMENTACAO_DOCUMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	private long id;
	
	/** Identificador do documento anexado na base DOC.DOCUMENTO */
    @Column(name="ID_DOCUMENTO")
	private long idDocumento;
	
    /** Identificador do tipo de documento vinculado ao anexo */
    @ManyToOne
	@Fetch(FetchMode.JOIN) 
    @JoinColumn(name="ID_TIPO_DOCUMENTO")
    private TipoDocumento tipoDocumento;
    
    /** Referência do detalhe da documentação */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
    @JoinColumn(name="ID_DOCUMENTACAO_DETALHE")
	private DocumentacaoDetalhe detalhe;
	
	/** Responsável por identificar se o documento fará parte da avaliação do programa  */
	@Column(name="IN_DOCUMENTO_AVALIACAO")
	private boolean documentoAvaliacao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	/** Arquivo anexado */
	@Transient
	private Arquivo arquivo;
	
	public void inicializar(){
		tipoDocumento = new TipoDocumento();
		detalhe = new DocumentacaoDetalhe();
	}
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public TipoDocumento getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(TipoDocumento tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public DocumentacaoDetalhe getDetalhe() {
		return detalhe;
	}

	public void setDetalhe(DocumentacaoDetalhe detalhe) {
		this.detalhe = detalhe;
	}

	public boolean isDocumentoAvaliacao() {
		return documentoAvaliacao;
	}

	public void setDocumentoAvaliacao(boolean documentoAvaliacao) {
		this.documentoAvaliacao = documentoAvaliacao;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	@Override
	public Arquivo getArquivo() {
		return arquivo;
	}

	@Override
	public void setArquivo(Arquivo a) {
		this.arquivo = a;
	}

	@Override
	public Long getLimiteArquivo() {
		return (LIMITE_TAMANHO_ARQUIVO)/(1024^2);
	}

	@Override
	@Deprecated
	public void setLimiteArquivo(Long limite) {
		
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
		
		if(obj instanceof DocumentacaoDocumento){
			if(this.getId() != 0)
				return ((DocumentacaoDocumento)obj).getId() == this.getId();
		}
		return false;
	}
}
