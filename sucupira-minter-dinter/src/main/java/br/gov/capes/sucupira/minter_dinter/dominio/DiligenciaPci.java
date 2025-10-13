package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="diligencia_pci", schema="ppg_minter_dinter")
public class DiligenciaPci implements PersistDBLog {
	
	public static final long DOCUMENTAL = 1;
	
	public static final long TECNICA = 2;
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.sq_diligencia_pci", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_DILIGENCIA_PCI")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PROPOSTA_MINTER_DINTER ")
	private PropostaMinterDinter proposta;
	
	@Column(name="TP_DILIGENCIA")
	private long tpDiligencia;
	
	@Column(name="ID_DOCUMENTO")
	private Long idDocumento;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_CADASTRO")
	private Date dataCadastro;
	
	@Lob
	@Column(name="TX_JUSTIFICATIVA_SOLICITACAO ", columnDefinition="CLOB")
	private String justificativaSolicitacao;
	
	@Lob
	@Column(name="TX_JUSTIFICATIVA_RETORNO", columnDefinition="CLOB")
	private String justificativaResposta;
	
	@Lob
	@Column(name="TX_JUSTIFICATIVA_RESPOSTA", columnDefinition="CLOB")
	private String justificativaRetorno;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private Arquivo arquivo;
	
	public String getDescricaoTpDiligencia() {
		return tpDiligencia == DOCUMENTAL ? "Diligência Documental" : "Diligência Técnica";
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaMinterDinter getProposta() {
		return proposta;
	}

	public void setProposta(PropostaMinterDinter proposta) {
		this.proposta = proposta;
	}

	public long getTpDiligencia() {
		return tpDiligencia;
	}

	public void setTpDiligencia(long tpDiligencia) {
		this.tpDiligencia = tpDiligencia;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public String getJustificativaSolicitacao() {
		return justificativaSolicitacao;
	}

	public void setJustificativaSolicitacao(String justificativaSolicitacao) {
		this.justificativaSolicitacao = justificativaSolicitacao;
	}

	public String getJustificativaResposta() {
		return justificativaResposta;
	}

	public void setJustificativaResposta(String justificativaResposta) {
		this.justificativaResposta = justificativaResposta;
	}

	public String getJustificativaRetorno() {
		return justificativaRetorno;
	}

	public void setJustificativaRetorno(String justificativaRetorno) {
		this.justificativaRetorno = justificativaRetorno;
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
		return getDhUltimaAlteracao();
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}
	
}