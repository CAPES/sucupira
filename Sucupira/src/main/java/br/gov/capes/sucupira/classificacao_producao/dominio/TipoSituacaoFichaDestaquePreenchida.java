package br.gov.capes.sucupira.classificacao_producao.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="TP_SIT_FICHA_DEST_PREENCHIDA", schema="PPG_CLASSIFICACAO_PRODUCAO")
public class TipoSituacaoFichaDestaquePreenchida {
	
	/** Constante que indica a ficha ainda não foi preenchida */
	public static final long NAO_PREENCHIDA = 1;
	public static final String NAO_PREENCHIDA_DESC = "NÃO PREENCHIDA";
	
	/** Constante que indica a ficha está incompleta */
	public static final long INCOMPLETA = 2;
	public static final String INCOMPLETA_DESC = "INCOMPLETA";
	
	/** Constante que indica a ficha está finalizada */
	public static final long FINALIZADA = 3;
	public static final String FINALIZADA_DESC = "FINALIZADA";
	
	/** Constante que indica a ficha está disponível para homologaçao */
	public static final long DISPONIBILIZADA_PARA_HOMOLOGACAO = 4;
	public static final String DISPONIBILIZADA_PARA_HOMOLOGACAO_DESC = "DISPONIBILIZADA PARA HOMOLOGAÇÃO";
	
	/** Indica que a ficha está pendente de homologação ou incompleta*/
	public final static long PENDENTE_HOMOLOGACAO_INCOMPLETA = 5;
	public final static String PENDENTE_HOMOLOGACAO_INCOMPLETA_DESC = "PENDENTE HOMOLOGAÇÃO/INCOMPLETA";
	
	/** Indica que a ficha está pendende de homologação ou finalizada */
	public final static long PENDENTE_HOMOLOGACAO_FINALIZADA = 6;
	public final static String PENDENTE_HOMOLOGACAO_FINALIZADA_DESC = "PENDENTE HOMOLOGACAO/FINALIZADA";
	
	/** Indica que a ficha foi homologada */
	public final static long HOMOLOGADA = 7;
	public final static String HOMOLOGADA_DESC = "HOMOLOGADA";
	
	/** Indica que a ficha foi retornada */
	public final static long RETORNADA = 8;
	public final static String RETORNADA_DESC = "RETORNADA";
	
	/** Indica que a ficha foi estornada */
	public final static long ESTORNADA = 9;
	public final static String ESTORNADA_DESC = "ESTORNADA";

	/** Indica que a ficha está desbloqueada */
	public final static long DESBLOQUEADA = 10;
	public final static String DESBLOQUEADA_DESC = "DESBLOQUEADA";

	
	
	/** Identificador da entidade */
	@Id
	@Column(name="ID_TP_SIT_FIC_DEST_PREENCHIDA")
	private long id;
	
	/** Descrição da situação da ficha */
	@Column(name="DS_TP_SIT_FIC_DEST_PREENCHIDA")
	private String descricao;
	
	/**
	 * Construtor
	 */
	public TipoSituacaoFichaDestaquePreenchida(){
		
	}
	
	public TipoSituacaoFichaDestaquePreenchida(long id){
		this.id = id;
	}
	
	/**
	 * Construtor
	 */
	public TipoSituacaoFichaDestaquePreenchida(long id, String descricao){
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
	 * Indica que está incompleta
	 * 
	 * @return
	 */
	public boolean isIncomleta(){
		return id == INCOMPLETA;
	}
	
	/**
	 * Indica que está finalizada
	 * 
	 * @return
	 */
	public boolean isFinalizada(){
		return id == FINALIZADA;
	}
	
	/**
	 * Indica que está disponível para Homologação
	 * 
	 * @return
	 */
	public boolean isDisponivelHomologacao(){
		return id == DISPONIBILIZADA_PARA_HOMOLOGACAO;
	}
	
	/**
	 * Indica que está pendente homologação / incompleta
	 * 
	 * @return
	 */
	public boolean isPendenteHomologacaoIncompleta() {
		return id == PENDENTE_HOMOLOGACAO_INCOMPLETA;
	}
	
	/**
	 * Indica que está pendente homologação / finalizada
	 * 
	 * @return
	 */
	public boolean isPendenteHomologacaoFinalizada() {
		return id == PENDENTE_HOMOLOGACAO_FINALIZADA;
	}
	
	/**
	 * Indica que está homologada
	 * 
	 * @return
	 */
	public boolean isHomologada(){
		return id == HOMOLOGADA;
	}
	
	/**
	 * Indica que foi retornada
	 * 
	 * @return
	 */
	public boolean isRetornada(){
		return id == RETORNADA;
	}
	
	/**
	 * Indica que foi estornada
	 * 
	 * @return
	 */
	public boolean isEstornada(){
		return id == ESTORNADA;
	}

	/**
	 * Indica que está desbloqueada
	 * 
	 * @return
	 */
	public boolean isDesbloqueada(){
		return id == DESBLOQUEADA;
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
		
		if(obj instanceof TipoSituacaoFichaDestaquePreenchida){
			if(this.getId() != 0)
				return ((TipoSituacaoFichaDestaquePreenchida)obj).getId() == this.getId();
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