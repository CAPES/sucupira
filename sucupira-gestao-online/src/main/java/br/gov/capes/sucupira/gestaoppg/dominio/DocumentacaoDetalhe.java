package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * 
 * Entidade responsável por armazenar os detalhes da documentação de programa
 * 
 * @author taeko
 *
 */

@Entity
@Table(schema="PPG_GESTAO",name="DOCUMENTACAO_DETALHE")
public class DocumentacaoDetalhe implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@Column(name="ID_DOCUMENTACAO_DETALHE")
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_GESTAO.SQ_DOCUMENTACAO_DETALHE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	private long id;
	
	/** Ano base de referência da documentação */
	@Column(name="AN_BASE")
	private long anoBase;
	
	/** Assunto relacionado a documentação */
	@Column(name="DS_ASSUNTO")
	private String assunto;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	/** Associação do detalhe com o programa. */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="detalhe")
	private List<DocumentacaoPrograma> documentacaoPrograma;
	
	/** Associação do detalhe com os documentos. */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="detalhe")
	private List<DocumentacaoDocumento> documentacaoDocumento;
	
	@Transient
	private String tipoSolicitacao;
	
	@Transient
	private int numeroSolicitacao;
	
	@Transient
	private Long anoSolicitacao;
	
	@Transient
	private String nmTpDocumento;
	
	@Transient
	private String codigoPrograma;
	
	@Transient
	private String nomePrograma;
	
	@Transient
	private String nomeIes;
	
	@Transient
	private String siglaIes;
	
	@Transient
	private String nomeModalidade;
	
	@Transient
	private String grauAcademico;
	
	@Transient
	private String areaAvaliacao;
	
	@Transient
	private String nomeDocumento;
	
	@Transient
	private String docUtilizadoNaAvaliacao;
	
	
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public long getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(long anoBase) {
		this.anoBase = anoBase;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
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

	public List<DocumentacaoPrograma> getDocumentacaoPrograma() {
		return documentacaoPrograma;
	}

	public void setDocumentacaoPrograma(
			List<DocumentacaoPrograma> documentacaoPrograma) {
		this.documentacaoPrograma = documentacaoPrograma;
	}

	public List<DocumentacaoDocumento> getDocumentacaoDocumento() {
		return documentacaoDocumento;
	}

	public void setDocumentacaoDocumento(
			List<DocumentacaoDocumento> documentacaoDocumento) {
		this.documentacaoDocumento = documentacaoDocumento;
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
		
		if(obj instanceof DocumentacaoDetalhe){
			if(this.getId() != 0)
				return ((DocumentacaoDetalhe)obj).getId() == this.getId();
		}
		return false;
	}

	public String getNmTpDocumento() {
		return nmTpDocumento;
	}

	public void setNmTpDocumento(String nmTpDocumento) {
		this.nmTpDocumento = nmTpDocumento;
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

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public String getNomeModalidade() {
		return nomeModalidade;
	}

	public void setNomeModalidade(String nomeModalidade) {
		this.nomeModalidade = nomeModalidade;
	}

	public String getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(String grauAcademico) {
		this.grauAcademico = grauAcademico;
	}

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getNomeDocumento() {
		return nomeDocumento;
	}

	public void setNomeDocumento(String nomeDocumento) {
		this.nomeDocumento = nomeDocumento;
	}

	public String getDocUtilizadoNaAvaliacao() {
		return docUtilizadoNaAvaliacao;
	}

	public void setDocUtilizadoNaAvaliacao(String docUtilizadoNaAvaliacao) {
		this.docUtilizadoNaAvaliacao = docUtilizadoNaAvaliacao;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getTipoSolicitacao() {
		return tipoSolicitacao;
	}

	public void setTipoSolicitacao(String tipoSolicitacao) {
		this.tipoSolicitacao = tipoSolicitacao;
	}

	public int getNumeroSolicitacao() {
		return numeroSolicitacao;
	}

	public void setNumeroSolicitacao(int numeroSolicitacao) {
		this.numeroSolicitacao = numeroSolicitacao;
	}

	public Long getAnoSolicitacao() {
		return anoSolicitacao;
	}

	public void setAnoSolicitacao(Long anoSolicitacao) {
		this.anoSolicitacao = anoSolicitacao;
	}
	
	
	
}
