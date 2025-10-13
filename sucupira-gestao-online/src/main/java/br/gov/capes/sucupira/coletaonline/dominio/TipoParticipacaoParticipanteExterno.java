package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade que representa a ligação entre o Tipo de Participação
 * a um participante externo
 * 
 * @author Jusabe Samuel
 *
 */

@Entity
@Table(name="TP_PARTICIPACAO_PARTICIPANTE", schema="ppg_online")
public class TipoParticipacaoParticipanteExterno implements PersistDBLog{
	
	public static final String DS_INSERT_OUTRO = "INSERT_OUTRO";
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_TP_PARTICIPACAO_PARTICIPANT", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TP_PART_PARTICIPANTE")
	private long id;
	
	/** Representa o tipo de participação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_TP_PARTICIPACAO")
	private TipoParticipacao tipoParticipacao;
	
	/** Representa os participantes externos em programa de pós-graduação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_PARTICIPANTE_PPG_IES")
	private ParticipanteProgramaIes participanteProgramaIes;
	
	/** Indica a data de início da participação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dataInicio;
	
	/** Indica a data de fim da participação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private int index;
	
	/**
	 * Construtor
	 */
	public TipoParticipacaoParticipanteExterno(){
		tipoParticipacao = new TipoParticipacao();
		participanteProgramaIes = new ParticipanteProgramaIes();
		index = -1;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoParticipacao getTipoParticipacao() {
		return tipoParticipacao;
	}

	public void setTipoParticipacao(TipoParticipacao tipoParticipacao) {
		this.tipoParticipacao = tipoParticipacao;
	}

	public ParticipanteProgramaIes getParticipanteProgramaIes() {
		return participanteProgramaIes;
	}

	public void setParticipanteProgramaIes(
			ParticipanteProgramaIes participanteProgramaIes) {
		this.participanteProgramaIes = participanteProgramaIes;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TipoParticipacaoParticipanteExterno){
			if(this.getId() != 0)
				return ((TipoParticipacaoParticipanteExterno)obj).getId() == this.getId();
		}
		return false;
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

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}
	
	public String getDescricao() {
		
		if (ValidatorUtil.isNotEmpty(tipoParticipacao) && ValidatorUtil.isNotEmpty(tipoParticipacao.getNome())) {
			String retorno = "%s (%s à %s)";
			return String.format(retorno, tipoParticipacao.getNome(), 
					ValidatorUtil.isNotEmpty(dataInicio) ? StringUtil.formataData(dataInicio) : "-", 
					ValidatorUtil.isNotEmpty(dataFim) ? StringUtil.formataData(dataFim) : "-");
		}
		
		return "";
	}
}
