package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDB;

@Entity
@Table(name="TP_SITUACAO_AVALIACAO_PROGRAMA", schema="PPG_AVALIACAO")
public class TipoSituacaoAvaliacaoPrograma implements PersistDB {

	public static final long PENDENTE_ANALISE_MERITO = 1;
	public static final long PENDENTE_ANALISE_MERITO_ORDEM = 1;
	public static final String PENDENTE_ANALISE_MERITO_DESC = "Pendente Análise de Mérito";
	
	public static final long ANALISADO_PELA_AREA_AVALIACAO = 2;
	public static final long ANALISADO_PELA_AREA_AVALIACAO_ORDEM = 2;
	public static final String ANALISADO_PELA_AREA_AVALIACAO_DESC = "Analisado pela Área de Avaliação";
	
	public static final long PENDENTE_HOMOLOGACAO_CTC = 3;
	public static final long PENDENTE_HOMOLOGACAO_CTC_ORDEM = 4;
	public static final String PENDENTE_HOMOLOGACAO_CTC_DESC = "Pendente Homologação do CTC-ES";
	
	public static final long HOMOLOGADO_PELO_CTC = 4;
	public static final long HOMOLOGADO_PELO_CTC_ORDEM = 5;
	public static final String HOMOLOGADO_PELO_CTC_DESC = "Homologado pelo CTC-ES";
	
	public static final long RESULTADO_PUBLICADO_ANALISE = 5;
	public static final long RESULTADO_PUBLICADO_ANALISE_ORDEM = 7;
	public static final String RESULTADO_PUBLICADO_ANALISE_DESC = "Resultado Publicado - Análise";
	
	public static final long RECONSIDERACAO_ENVIADA_PRO_REITORIA = 6;
	public static final long RECONSIDERACAO_ENVIADA_PRO_REITORIA_ORDEM = 8;
	public static final String RECONSIDERACAO_ENVIADA_PRO_REITORIA_DESC = "Reconsideração Enviada para a Pró-reitoria";
	
	public static final long PENDENTE_ANALISE_MERITO_RECONSIDERACAO = 7;
	public static final long PENDENTE_ANALISE_MERITO_RECONSIDERACAO_ORDEM = 12;
	public static final String PENDENTE_ANALISE_MERITO_RECONSIDERACAO_DESC = "Pendente Análise de Mérito - Reconsideração";
	
	public static final long ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO = 8;
	public static final long ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO_ORDEM = 13;
	public static final String ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO_DESC = "Analisado pela Área de Avaliação - Reconsideração";
	
	public static final long PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO = 9;
	public static final long PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO_ORDEM = 15;
	public static final String PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC = "Pendente Homologação do CTC-ES - Reconsideração";
	
	public static final long HOMOLOGADO_PELO_CTC_RECONSIDERACAO = 10;
	public static final long HOMOLOGADO_PELO_CTC_RECONSIDERACAO_ORDEM = 16;
	public static final String HOMOLOGADO_PELO_CTC_RECONSIDERACAO_DESC = "Homologado pelo CTC-ES - Reconsideração";
	
	public static final long RESULTADO_PUBLICADO_RECONSIDERACAO = 11;
	public static final long RESULTADO_PUBLICADO_RECONSIDERACAO_ORDEM = 18;
	public static final String RESULTADO_PUBLICADO_RECONSIDERACAO_DESC = "Resultado Publicado - Reconsideração";
	
	/** Indica que a avaliação do programa sofreu estorno */
	public final static long ESTORNADA_AVALIACAO_AREA = 12;
	public final static long ESTORNADA_AVALIACAO_AREA_ORDEM = 3;
	public final static String ESTORNADA_AVALIACAO_AREA_DESC = "Estornada Avaliação da Área";
	
	/** Indica que a homologação da avaliação do programa sofreu estorno */
	public final static long ESTORNADA_HOMOLOGACAO_CTC = 13;
	public final static long ESTORNADA_HOMOLOGACAO_CTC_ORDEM = 6;
	public final static String ESTORNADA_HOMOLOGACAO_CTC_DESC = "Estornada Homologação do CTC-ES";
	
	public final static long RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA = 14;
	public final static long RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA_ORDEM = 11;
	public final static String RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA_DESC = "Reconsideração Homologada pela Pró-Reitoria";
	
	public final static long RECONSIDERACAO_RECUSADA_PRO_REITORIA = 15;
	public final static long RECONSIDERACAO_RECUSADA_PRO_REITORIA_ORDEM = 10;
	public final static String RECONSIDERACAO_RECUSADA_PRO_REITORIA_DESC = "Reconsideração Recusada pela Pró-Reitoria";
	
	public final static long RECONSIDERACAO_RETORNADA_PRO_REITORIA = 16;
	public final static long RECONSIDERACAO_RETORNADA_PRO_REITORIA_ORDEM = 9;
	public final static String RECONSIDERACAO_RETORNADA_PRO_REITORIA_DESC = "Reconsideração Retornada pela Pró-Reitoria";
	
	public final static long RECOMENDADO = 17;
	public final static long RECOMENDADO_ORDEM = 19;
	public final static String RECOMENDADO_DESC = "Recomendado";
	
	public final static long ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO = 18;
	public final static long ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO_ORDEM = 14;
	public final static String ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO_DESC = "Estornada Avaliação da Área - Reconsideração";
	
	public final static long ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO = 19;
	public final static long ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO_ORDEM = 17;
	public final static String ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC = "Estornada Homologação  do CTC-ES - Reconsideração";
	
	public final static long NAO_RECOMENDADO = 20;
	public final static long NAO_RECOMENDADO_ORDEM = 20;
	public final static String NAO_RECOMENDADO_DESC = "Não Recomendado";
	
	private static final Map<Long,String> NOME_SITUACAO = new HashMap<Long, String>(){
		{
			put(PENDENTE_ANALISE_MERITO,PENDENTE_ANALISE_MERITO_DESC);
			put(ANALISADO_PELA_AREA_AVALIACAO,ANALISADO_PELA_AREA_AVALIACAO_DESC);
			put(ESTORNADA_AVALIACAO_AREA,ESTORNADA_AVALIACAO_AREA_DESC);
			put(PENDENTE_HOMOLOGACAO_CTC,PENDENTE_HOMOLOGACAO_CTC_DESC);
			put(HOMOLOGADO_PELO_CTC,HOMOLOGADO_PELO_CTC_DESC);
			put(ESTORNADA_HOMOLOGACAO_CTC,ESTORNADA_HOMOLOGACAO_CTC_DESC);
			put(RESULTADO_PUBLICADO_ANALISE,RESULTADO_PUBLICADO_ANALISE_DESC);
			put(RECONSIDERACAO_ENVIADA_PRO_REITORIA,RECONSIDERACAO_ENVIADA_PRO_REITORIA_DESC);
			put(RECONSIDERACAO_RETORNADA_PRO_REITORIA,RECONSIDERACAO_RETORNADA_PRO_REITORIA_DESC);
			put(RECONSIDERACAO_RECUSADA_PRO_REITORIA,RECONSIDERACAO_RECUSADA_PRO_REITORIA_DESC);
			put(RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA,RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA_DESC);
			put(PENDENTE_ANALISE_MERITO_RECONSIDERACAO,PENDENTE_ANALISE_MERITO_RECONSIDERACAO_DESC);
			put(ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO,ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO_DESC);
			put(ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO,ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO_DESC);
			put(PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO,PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC);
			put(HOMOLOGADO_PELO_CTC_RECONSIDERACAO,HOMOLOGADO_PELO_CTC_RECONSIDERACAO_DESC);
			put(ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO,ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC);
			put(RESULTADO_PUBLICADO_RECONSIDERACAO,RESULTADO_PUBLICADO_RECONSIDERACAO_DESC);
			put(RECOMENDADO,RECOMENDADO_DESC);
			put(NAO_RECOMENDADO,NAO_RECOMENDADO_DESC);
		}
	};
	
	@Id
	@Column(name="ID_TP_SITUACAO_AVAL_PROG")
	private long id;
	
	@Column(name="DS_TP_SITUACAO_AVAL_PROG")
	private String descricao;
	
	@Column(name="NR_ORDEM")
	private long ordem;

	public TipoSituacaoAvaliacaoPrograma() {
	}
	
	public TipoSituacaoAvaliacaoPrograma(long id) {
		super();
		this.id = id;
	}
	
	public TipoSituacaoAvaliacaoPrograma(long id, String descricao) {
		super();
		this.id = id;
		this.descricao = descricao;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	
	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
	}

	public boolean isPendenteAnaliseMerito(){
		return id == PENDENTE_ANALISE_MERITO;
	}
	
	public boolean isAnalisadaAreaAvaliacao(){
		return id == ANALISADO_PELA_AREA_AVALIACAO;
	}
	
	public boolean isPendenteHomologacaoCTC(){
		return id == PENDENTE_HOMOLOGACAO_CTC;
	}
	
	public boolean isHomologadoCTC(){
		return id == HOMOLOGADO_PELO_CTC;
	}
	
	public boolean isResultadoPublicadoAnalise(){
		return id == RESULTADO_PUBLICADO_ANALISE;
	}
	
	public boolean isReconsideracaoEnviadaProReitoria(){
		return id == RECONSIDERACAO_ENVIADA_PRO_REITORIA;
	}
	
	public boolean isPendenteAnaliseMeritoReconsideracao(){
		return id == PENDENTE_ANALISE_MERITO_RECONSIDERACAO;
	}
	
	public boolean isAnalisadoPelaAreaReconsideracao(){
		return id == ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO;
	}
	
	public boolean isPendenteHomologacaoCTCReconsideracao(){
		return id == PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO;
	}
	
	public boolean isHomologadoCTCReconsideracao(){
		return id == HOMOLOGADO_PELO_CTC_RECONSIDERACAO;
	}
	
	public boolean isResultadoPublicadoReconsideracao(){
		return id == RESULTADO_PUBLICADO_RECONSIDERACAO;
	}
	
	public boolean isEstornadaAvaliacaoArea(){
		return id == ESTORNADA_AVALIACAO_AREA;
	}
	
	public boolean isEstornadaHomologacaoCtc(){
		return id == ESTORNADA_HOMOLOGACAO_CTC;
	}
	
	public boolean isHomologadaProReitoria(){
		return id == RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA;
	}	
	
	public boolean isRecusadaProReitoria(){
		return id == RECONSIDERACAO_RECUSADA_PRO_REITORIA;
	}
	
	public boolean isRetornadaProReitoria(){
		return id == RECONSIDERACAO_RETORNADA_PRO_REITORIA;
	}
	
	public boolean isEstornadaAvaliacaoAreaReconsideracao(){
		return id == ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO;
	}
	
	public boolean isEstornadaHomologacaoCTCReconsideracao(){
		return id == ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO;
	}
	
	public List<TipoSituacaoAvaliacaoPrograma> getSituacoesEnvioEmail(){
		return new ArrayList<TipoSituacaoAvaliacaoPrograma>(){
			{
				add(new TipoSituacaoAvaliacaoPrograma(RESULTADO_PUBLICADO_ANALISE));
				add(new TipoSituacaoAvaliacaoPrograma(RESULTADO_PUBLICADO_RECONSIDERACAO));
				add(new TipoSituacaoAvaliacaoPrograma(RECONSIDERACAO_ENVIADA_PRO_REITORIA));
				add(new TipoSituacaoAvaliacaoPrograma(RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA));
				add(new TipoSituacaoAvaliacaoPrograma(RECONSIDERACAO_RECUSADA_PRO_REITORIA));
				add(new TipoSituacaoAvaliacaoPrograma(RECONSIDERACAO_RETORNADA_PRO_REITORIA));
				add(new TipoSituacaoAvaliacaoPrograma(RECOMENDADO));
				add(new TipoSituacaoAvaliacaoPrograma(NAO_RECOMENDADO));
			}
		};
	}
	
	public boolean isTipoSituacaoEnvioEmail(){
		return getSituacoesEnvioEmail().contains(this);
	}
	
	public static String getNomeSituacaoAvaliacao(Long id){
		return NOME_SITUACAO.get(id);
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
		
		if(obj instanceof TipoSituacaoAvaliacaoPrograma){
			if(this.getId() != 0)
				return ((TipoSituacaoAvaliacaoPrograma) obj).getId() == this.getId();
		}
		return false;
	}
}
