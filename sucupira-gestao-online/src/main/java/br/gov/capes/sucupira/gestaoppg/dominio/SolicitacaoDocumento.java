package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;


/**
 * Entidade responsável por armazenar os documentos associados a uma solicitação de alteração de curso ou programa
 * 
 * @author Gabriel Rodrigues
 *
 */

@Entity
@Table(name="SOLICITACAO_DOCUMENTO", schema="PPG_GESTAO")
public class SolicitacaoDocumento implements PersistDBLog, EntidadeArquivo {
	
	public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = ArquivoUtil.mbyteToByte(10);
	
	public static final List<String> EXTENSOES_COMPATIVEIS = new ArrayList<String>(){
		{
			add("doc");add("docx");add("odt");add("pdf");add("jpeg");add("jpg");add("png");add("gif");add("bmp");
		}
	};

	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_GESTAO.SQ_SOLICITACAO_ALTERACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_solicitacao_documento")
	private long id;
	
	/** Representa uma Solicitação de Alteração */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_SOLICITACAO")
	private SolicitacaoCoordenador solicitacao;
	
	/** Identificador do Documento */
	@Column(name="ID_DOCUMENTO")
	private long idDocumento;
	
	/** Identificador do Tipo do Documento */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_TIPO_DOCUMENTO")
	private TipoDocumento tipoDocumento;
	
	/** Usuário que realizou a última alteração.  */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Column(name="DH_ULTIMA_ALTERACAO")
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

	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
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
		
		if(obj instanceof SolicitacaoDocumento){
			if(this.getId() != 0)
				return ((SolicitacaoDocumento)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public Long getLimiteArquivo() {
		return TAMANHO_MAXIMO_ARQUIVO_BYTE;
	}
	
	@Override
	public void setLimiteArquivo(Long limite) {
		
	}
}