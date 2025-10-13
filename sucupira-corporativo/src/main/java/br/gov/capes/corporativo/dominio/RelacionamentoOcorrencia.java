package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.cadastropessoas.modelo.HistoricoRelacionamento;

/**
 * Entidade que representa o relacionamento de ocorrência
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="relacionamento_ocorrencia", schema="corporativo")
@Immutable
@Inheritance(strategy=InheritanceType.JOINED)
public class RelacionamentoOcorrencia implements PersistDBLog, DominioServicoPessoa<HistoricoRelacionamento>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.SQ_RELACIONAMENTO_OCORRENCIA", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_relacionamento_ocorrencia")
	private long id;
	
	/** Representa o relacionamento pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamento;
	
	/** Indica a data de inicio do relacionamento de ocorrência */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_inicio_relacionamento")
	private Date dtInicioRelacionamento;
	
	/** Indica a data de fim do relacionamento de ocorrência */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_fim_relacionamento")
	private Date dtFimRelacionamento;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor padrão
	 */
	public RelacionamentoOcorrencia(){
		relacionamento = new RelacionamentoPessoa();
	}
 	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public Date getDtInicioRelacionamento() {
		return dtInicioRelacionamento;
	}

	public void setDtInicioRelacionamento(Date dtInicioRelacionamento) {
		this.dtInicioRelacionamento = dtInicioRelacionamento;
	}

	public Date getDtFimRelacionamento() {
		return dtFimRelacionamento;
	}

	public void setDtFimRelacionamento(Date dtFimRelacionamento) {
		this.dtFimRelacionamento = dtFimRelacionamento;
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
	
	@Override
	public void dtoToDominio(HistoricoRelacionamento dto) {
		if(dto.getId() != null)
			this.setId(dto.getId());
		if(dto.getDataFimRelacionamento() != null)
			this.setDtFimRelacionamento(dto.getDataFimRelacionamento().toDate());
		if(dto.getDataInicioRelacionamento() != null)
			this.setDtInicioRelacionamento(dto.getDataInicioRelacionamento().toDate());
		if(dto.getDataUltimaAlteracao() != null)
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		
		this.setDsUsuarioUltimaAlteracao(dto.getUsuarioUltimaAlteracao());
		
	}

	@Override
	public void dominioToDto(HistoricoRelacionamento dto) {
		if(this.getId() > 0)
			dto.setId(this.id);
		if(this.getDhUltimaAlteracao() != null)
			dto.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.dhUltimaAlteracao));
		if(this.getDtInicioRelacionamento() != null)
			dto.setDataInicioRelacionamento(LocalDateTime.fromDateFields(this.dtInicioRelacionamento));
		if(this.getDtFimRelacionamento() != null)
			dto.setDataFimRelacionamento(LocalDateTime.fromDateFields(this.dtFimRelacionamento));
		dto.setUsuarioUltimaAlteracao(dsUsuarioUltimaAlteracao);
		
	}
	
}
