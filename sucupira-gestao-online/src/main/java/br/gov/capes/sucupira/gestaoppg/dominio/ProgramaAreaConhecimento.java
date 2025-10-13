package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaConhecimento;

/**
 * Entidade que representa a associação entre Programa e Area de Conhecimento
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="PROGRAMA_PPG_AREA_CONHECIMENTO",schema="ppg_gestao")
public class ProgramaAreaConhecimento implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_PROGRAMA_PPG_AREA_CONHECIME", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PROGRAMA_AREA_CONHECIMENTO")
	private long id;
	
	/** Associa a entidade Programa com a entidade ProgramaAeraConhecimento */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Associa a entidade AreaConhecimento com a entidade ProgramaAreaConhecimento*/
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_AREA_CONHECIMENTO")
	private AreaConhecimento areaConhecimento;
	
	/** Data de início */
	@Column(name="DH_INICIO")
	private Date dataInicio;
	
	/** Data de fim */
	@Column(name="DH_FIM")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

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

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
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
}
