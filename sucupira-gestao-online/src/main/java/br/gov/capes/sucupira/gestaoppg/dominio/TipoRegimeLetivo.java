package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade destina-se a manutenção do cadastro de regime letivo
 * 
 * @author Igor Linnik
 * @author Mário Melo
 *
 */
@Entity
@Table(name="TIPO_REGIME_LETIVO",schema="ppg_gestao")
public class TipoRegimeLetivo  implements PersistDBLog {
	
	public static final long BIMESTRAL = 1;
	public static final long TRIMESTRAL = 2;
	public static final long QUADRIMESTRAL = 3;
	public static final long SEMESTRAL = 4;
	public static final long ANUAL = 5;
	public static final long OUTRO_NAO_INFORMADO = 6;

	/** Chave Primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_TIPO_REGIME_LETIVO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TIPO_REGIME_LETIVO")
	private long id;

	/** Armazena a denominação do tipo de regime letivo */
	@Column(name="NM_TIPO_REGIME_LETIVO")
	private String denominacao;
	
	/** Indica o número de ocorrências durante o ano */
	@Column(name="QT_OCORRENCIA_ANUAL")
	private Integer quantidadeOcorrenciasAnual;
	
	/** Indica a descrição do regime letivo */
	@Column(name="DS_TIPO_REGIME_LETIVO")
	private String descricao;
	
	/** Indica a data de início do regime letivo */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Indica a data de conclusão do regime letivo */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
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

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}

	public Integer getQuantidadeOcorrenciasAnual() {
		return quantidadeOcorrenciasAnual;
	}

	public void setQuantidadeOcorrenciasAnual(Integer quantidadeOcorrenciasAnual) {
		this.quantidadeOcorrenciasAnual = quantidadeOcorrenciasAnual;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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
	
	public boolean isBimestral() {
		return id == BIMESTRAL;
	}

	public boolean isTrimestral() {
		return id == TRIMESTRAL;
	}

	public boolean isQuadrimestral() {
		return id == QUADRIMESTRAL;
	}

	public boolean isSemestral() {
		return id == SEMESTRAL;
	}

	public boolean isAnual() {
		return id == ANUAL;
	}

	public boolean isOutroNaoInformado(){
		return id == OUTRO_NAO_INFORMADO;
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
		
		if(obj instanceof TipoRegimeLetivo){
			if(this.getId() != 0)
				return ((TipoRegimeLetivo)obj).getId() == this.getId();
		}
		return false;
	}
	
}
