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

import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoEtapaAdapter;
/**
 * Entidade que representa o tipo da etapa de avaliação
 * 
 * @author Anelisa Diógenes
 *
 */
@Entity
@Table(name="TP_ETAPA", schema = "ppg_avaliacao")
public class TipoEtapa implements TipoEtapaAdapter{
	
	/**
	 * AVALIAÇÃO DE PROGRAMAS
	 * Avaliação
	 * Acomanhamento
	 */
	
	/**
	 * AVALIAÇÂO DE CURSOS NOVOS
	 * Avaliação
	 * Triagem
	 * Reconsideração
	 */
	public static final long AVALIACAO = 1;
	public static final long ACOMPANHAMENTO = 2;
	public static final long TRIAGEM = 3;
	public static final long RECONSIDERACAO = 4;
	public static final long HOMOLOGACAO_CTC = 5;
	public static final long HOMOLOGACAO_RECONSIDERACAO = 6;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_TP_ETAPA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TP_ETAPA")
	private long id;
	
	/** Nome do tipo da etapa */
	@Column(name="NM_TP_ETAPA")
	private String nmTipoEtapa;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;

	public TipoEtapa() {
		super();
	}

	public TipoEtapa(long id) {
		super();
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmTipoEtapa() {
		return nmTipoEtapa;
	}

	public void setNmTipoEtapa(String nmTipoEtapa) {
		this.nmTipoEtapa = nmTipoEtapa;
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
	
	public boolean isAvaliacao(){
		return id == AVALIACAO;
	}
	
	public long getAvaliacao(){
		return AVALIACAO;
	}

	public boolean isTriagem(){
		return id == TRIAGEM;
	}
	
	public long getTriagem(){
		return TRIAGEM;
	}

	public boolean isHomologacaoCTC(){
		return id == HOMOLOGACAO_CTC;
	}
	
	public boolean isHomologacaoReconsideracaoCTC(){
		return id == HOMOLOGACAO_RECONSIDERACAO;
	}
	
	public long getHomologacaoCTC(){
		return HOMOLOGACAO_CTC;
	}

	public boolean isReconsideracao(){
		return id == RECONSIDERACAO;
	}
	
	public long getReconsideracao(){
		return RECONSIDERACAO;
	}
	
	public boolean isAcompanhamento(){
		return id == ACOMPANHAMENTO;
	}
	
	public long getAcompanhamento(){
		return ACOMPANHAMENTO;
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
		
		if(obj instanceof TipoEtapa){
			if(this.getId() != 0)
				return ((TipoEtapa)obj).getId() == this.getId();
		}
		return false;
	}
	
	public static List<SelectItem> getTiposEtapaAvaliacaoPrograma() {
		List<SelectItem> etapas = new ArrayList<SelectItem>();
		etapas.add(new SelectItem(AVALIACAO, "Avaliação"));
		etapas.add(new SelectItem(RECONSIDERACAO, "Reconsideração"));
		etapas.add(new SelectItem(HOMOLOGACAO_CTC, "Homologação CTC"));
		
		return etapas;
	}
	
}