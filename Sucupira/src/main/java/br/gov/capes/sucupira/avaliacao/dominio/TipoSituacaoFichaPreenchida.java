package br.gov.capes.sucupira.avaliacao.dominio;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoSituacaoFichaPreenchidaAdapter;

/**
 * Representa quais os tipos de situações existentes para o preenchimento da ficha de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="tp_situacao_ficha_preenchida", schema="ppg_avaliacao")
@Cacheable(true)
public class TipoSituacaoFichaPreenchida implements TipoSituacaoFichaPreenchidaAdapter{
	
	/** Constante que indica a ficha ainda não foi preenchida */
	public static final long NAO_PREENCHIDA = 1;
	public static final String NAO_PREENCHIDA_DESC = "NÃO PREENCHIDA";
	
	/** Constante que indica a ficha está em uso por outro consultor */
	public static final long EM_USO = 2;
	public static final String EM_USO_DESC = "EM USO";
	
	/** Constante que indica a ficha pode ser preenchida */
	public static final long DISPONIVEL_CONSISTENTE = 3;
	public static final String DISPONIVEL_CONSISTENTE_DESC = "DISPONÍVEL - CONSISTENTE";
	
	/** Constante que indica a ficha pode ser preenchida */
	public static final long DISPONIVEL_INCONSISTENTE = 4;
	public static final String DISPONIVEL_INCONSISTENTE_DESC = "DISPONÍVEL - INCONSISTENTE";
	
	/** Indica que a ficha foi chancelada pela avaliação */
	public final static long CHANCELADA_AVALIACAO = 6;
	public final static String CHANCELADA_AVALIACAO_DESC = "CHANCELADA PELA ÁREA DE AVALIAÇÃO";
	
	/** Indica que a ficha foi homologada pelo CTC */
	public final static long HOMOLOGADA_CTC = 7;
	public final static String HOMOLOGADA_CTC_DESC = "HOMOLOGADA PELO CTC-ES";
	
	/** Indica que a ficha foi solicitada para reconsideração */
	public final static long RECONSIDERACAO_ENVIADA = 8;
	public final static String RECONSIDERACAO_ENVIADA_DESC = "RECONSIDERAÇÃO ENVIADA PARA A PRÓ-REITORIA";
	
	/** Indica que a ficha foi homologada para reconsideração */
	public final static long SOLICITADA_RECONSIDERACAO = 10;
	public final static String SOLICITADA_RECONSIDERACAO_DESC = "SOLICITADA RECONSIDERAÇÃO";
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_tp_situacao_ficha_preenchid")
	private long id;
	
	/** Descrição da situação da ficha */
	@Column(name="ds_tp_situacao_ficha_preenchid")
	private String descricao;
	
	/**
	 * Construtor
	 */
	public TipoSituacaoFichaPreenchida(){
		
	}
	
	public TipoSituacaoFichaPreenchida(long id){
		this.id = id;
	}
	
	/**
	 * Construtor
	 */
	public TipoSituacaoFichaPreenchida(long id, String descricao){
		this.id = id;
		this.descricao = descricao;
	}
	
	/**
	 * Indica que a ficha não foi preenchida
	 * 
	 * @return
	 */
	public boolean isNaoPreenchida(){
		return id == NAO_PREENCHIDA;
	}
	
	/**
	 * Indica que está em uso
	 * 
	 * @return
	 */
	public boolean isEmUso(){
		return id == EM_USO;
	}
	
	/**
	 * Indica que está consistente ou disponível inconsistente
	 * 
	 * @return
	 */
	public boolean isDisponivel(){
		return id == DISPONIVEL_CONSISTENTE || id == DISPONIVEL_INCONSISTENTE;
	}
	
	/**
	 * Indica que está disponível/consistente
	 * 
	 * @return
	 */
	public boolean isDisponivelConsistente(){
		return id == DISPONIVEL_CONSISTENTE;
	}
	
	/**
	 * Indica que está disponível/inconsistente
	 * 
	 * @return
	 */
	public boolean isDisponivelInconsistente(){
		return id == DISPONIVEL_INCONSISTENTE;
	}
	
	/**
	 * Indica que está chancelada na etapa de avaliação
	 * 
	 * @return
	 */
	public boolean isChanceladaAvaliacao(){
		return id == CHANCELADA_AVALIACAO;
	}
	
	/**
	 * Indica que está homologada na etapa do ctc
	 * 
	 * @return
	 */
	public boolean isHomologadaCTC(){
		return id == HOMOLOGADA_CTC;
	}
	
	/**
	 * Indica que está solicitado uma reconsideração
	 * 
	 * @return
	 */
	public boolean isReconsideracaoEnviada(){
		return id == RECONSIDERACAO_ENVIADA;
	}

	/**
	 * Indica que está chancelada uma reconsideração
	 * 
	 * @return
	 */
	public boolean isSolicitadaReconsideracao(){
		return id == SOLICITADA_RECONSIDERACAO;
	}
	
	public long getId() {
		return id;
	}
	
	public void setId(long id) {
		this.id = id;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TipoSituacaoFichaPreenchida){
			if(this.getId() != 0)
				return ((TipoSituacaoFichaPreenchida)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
}