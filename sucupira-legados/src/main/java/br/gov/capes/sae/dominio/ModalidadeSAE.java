package br.gov.capes.sae.dominio;

import java.io.Serializable;

public class ModalidadeSAE implements Serializable{

	/** Modalidade da fase de avaliação*/
	public static final long AVALIACAO_APCN_ANALISE = 4;
	public static final long AVALIACAO_MINTER_DINTER = 5;
	
	/** Modalidade da fase de Reconsideração*/
	public static final long AVALIACAO_APCN_RECONSIDERACAO = 16;
	public static final long MINTER_DINTER_RECONSIDERACAO = 24;
	
	/** Modalidade da avaliação pós diligência*/
	public static final long AVALIACAO_APCN_DILIGENCIA = 15;
	
	/** Modalidade da fase de triagem*/
	public static final long TRIAGEM = 22;
	
	/** Modalidade da fase de homologação*/
	public static final long CTC = 23;
	public static final long CTC_ES = 25;
	
	/** Modalidade do processo de diligência*/
	public static final long VISITA_DILIGENCIA_AREA = 9;
	public static final long VISITA_DILIGENCIA_CTC = 17;
	
	public static final long QUALIS = 10;
	
	public static final long VISITA_3x3 = 6;
	public static final long VISITA_ACOMPANHAMENTO = 7;
	
	public static final long AVALIACAO_TRIENAL = 11;
	
	public static final long RECONSIDERACAO = 12;
	
	public static final long SEMINARIO_PREPARACAO = 14;
	
	/** Identificador do tipo da modalidade do SAE */
	private Long id;
	
	/** Nome do tipo da modalidade do SAE */
	private String nmModalidade;
	
	public ModalidadeSAE() {
	}

	public ModalidadeSAE(Long id) {
		super();
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNmModalidade() {
		return nmModalidade;
	}

	public void setNmModalidade(String nmModalidade) {
		this.nmModalidade = nmModalidade;
	}

	public boolean isEventoReavaliacao(){
		return id == AVALIACAO_APCN_DILIGENCIA;
	}
	
	public boolean isEventoPrimeiraAnalise(){
		return id == AVALIACAO_APCN_ANALISE;
	}
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ModalidadeSAE){
			if(this.getId() != 0)
				return ((ModalidadeSAE)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public String toString() {
		return nmModalidade;
	}
	
}