package br.gov.capes.sucupira.pcn.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.model.SelectItem;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o Status da admissibilidade (se houver) associada a proposta
 * 
 * @author Gabriel Rodrigues
 *
 */
@Entity
@Table(name="STATUS_ADMISSIBILIDADE", schema="PPG_PCN")
public class StatusAdmissibilidade implements PersistDBLog {
	
	public static final long ATENDE = 1;
	public static final long NAO_ATENDE = 2;
	
	/** Identificador do status de admissibilidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_PCN.SQ_STATUS_ADMISSIBILIDADE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_STATUS_ADMISSIBILIDADE", nullable = false)
	private long id;
	
	@OneToOne
	@JoinColumn(name="ID_PROP_PROGRAMA", nullable = false)
	private PropostaPrograma propostaPrograma;
	
	@Column(name="ST_ADMISSIBILIDADE", nullable = false)
	private Long statusAdmissibilidade;
	
	@Column(name="DS_JUSTIFICATIVA")
	private String justificativa;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO", nullable = false)
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração  */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO", nullable = false)
	private Date dhUltimaAlteracao;
	
	public StatusAdmissibilidade() {
	}

	public StatusAdmissibilidade(Long id) {
		this.id = id;
	}
	
	public String getDescricaoStatus() {
		if (statusAdmissibilidade == ATENDE)
			return "Atende";
		else if (statusAdmissibilidade == NAO_ATENDE)
			return "Não atende";
		else
			return "-";
	}
	
	public static List<SelectItem> getComboAdmissibilidade() {
		List<SelectItem> opcoesAdmissibilidade = new ArrayList<SelectItem>();
		
		opcoesAdmissibilidade.add(new SelectItem(StatusAdmissibilidade.ATENDE, "Atende"));
		opcoesAdmissibilidade.add(new SelectItem(StatusAdmissibilidade.NAO_ATENDE, "Não atende"));
		
		return opcoesAdmissibilidade;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}

	public Long getStatusAdmissibilidade() {
		return statusAdmissibilidade;
	}

	public void setStatusAdmissibilidade(Long statusAdmissibilidade) {
		this.statusAdmissibilidade = statusAdmissibilidade;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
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

}