package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.model.SelectItem;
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
 * Entidade que representa o Subtipo de uma etapa de avaliação
 * 
 * @author Anelisa Diógenes
 *
 */
@Entity
@Table(name="SUBTP_ETAPA", schema = "ppg_avaliacao")
public class SubtipoEtapa implements PersistDBLog {

	public static final long ANALISE = 1;
	public static final long RECONSIDERACAO = 2;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_SUBTIPO_ETAPA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SUBTP_ETAPA")
	private long id;
	
	/** Indica o nome do subtipo da etapa */
	@Column(name="NM_SUBTP_ETAPA")
	private String nmSubtipoEtapa;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;

	public SubtipoEtapa() {
		super();
	}

	public SubtipoEtapa(long id) {
		super();
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmSubtipoEtapa() {
		return nmSubtipoEtapa;
	}

	public void setNmSubtipoEtapa(String nmSubtipoEtapa) {
		this.nmSubtipoEtapa = nmSubtipoEtapa;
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

	public boolean isAnalise(){
		return id == ANALISE;
	}
	
	public boolean isReconsideracao(){
		return id == RECONSIDERACAO;
	}
	
	public static List<SelectItem> getSubtiposEtapaAvaliacaoPrograma() {
		List<SelectItem> subtiposEtapa = new ArrayList<SelectItem>();
		
		subtiposEtapa.add(new SelectItem(ANALISE, "Análise"));
		subtiposEtapa.add(new SelectItem(RECONSIDERACAO, "Reconsideração"));
		
		return subtiposEtapa;
	}
}
