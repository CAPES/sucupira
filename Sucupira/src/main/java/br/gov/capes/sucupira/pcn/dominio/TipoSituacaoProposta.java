package br.gov.capes.sucupira.pcn.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.TipoSituacaoPropostaAdapter;

/**
 * Representa o tipo da situação da proposta de programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_tp_situacao", schema="ppg_pcn")
public class TipoSituacaoProposta implements TipoSituacaoPropostaAdapter, Comparable<TipoSituacaoProposta>{
	
	/** Indica que a situação está Em Preenchimento */
	public final static long EM_PREENCHIMENTO = 1;
	/** Indica que a situação está Em Preenchimento */
	public final static String EM_PREENCHIMENTO_DESC = "Em Preenchimento";
	
	/** Indica que a situação está enviada */
	public final static long ENVIADA = 2;
	public final static String ENVIADA_DESC = "Enviada para a Pró-Reitoria";
	
	/** Indica que a situação está homologada pelo pró-reitor */
	public final static long HOMOLOGADA_PRO_REITOR = 3;
	public final static String HOMOLOGADA_PRO_REITOR_DESC = "Homologada pela Pró-Reitoria";
	
	/** Indica que a situação está pendente de triagem */
	public final static long PENDENTE_ENQUADRAMENTO_AREA = 4;
	public final static String PENDENTE_ENQUADRAMENTO_AREA_DESC = "Pendente de Enquadramento em Área";
	
	/** Indica que a situação está como triagem realizada */
	public final static long ENQUADRAMENTO_REALIZADO = 5;
	public final static String ENQUADRAMENTO_REALIZADO_DESC = "Enquadramento Realizado";
	
	/** Indica que a situação está recusada pela pró-reitoria */
	public final static long RECUSADA_PRO_REITORIA = 6;
	public final static String RECUSADA_PRO_REITORIA_DESC = "Recusada pela Pró-Reitoria";
	
	/** Indica que a situação foi retornada pelo gestor DAV na análise técnica */
	public final static long EM_DILIGENCIA_TECNICA = 7;
	public final static String EM_DILIGENCIA_TECNICA_DESC = "Em Diligência Técnica";
	
	/** Indica que a situação está aprovada tecnicamente pelo gestor DAV */
	public final static long VALIDADO_TECNICAMENTE = 8;
	public final static String VALIDADO_TECNICAMENTE_DESC = "Validado Tecnicamente";
	
	/** Indica que a situação está aprovada tecnicamente pelo gestor DAV, mas possui pendências */
	public final static long VALIDADO_TECNICAMENTE_PENDENCIAS = 9;
	public final static String VALIDADO_TECNICAMENTE_PENDENCIAS_DESC = "Validado Tecnicamente com Pendências";
	
	/** Indica que a situação foi retornada pelo gestor DAV na análise técnica */
	public final static long EM_DILIGENCIA_PROGRAMA = 10;
	public final static String EM_DILIGENCIA_PROGRAMA_DESC = "Em Diligência de Programa";
	
	/** Indica que a situação está como retornada */
	public final static long RETORNADA_PRO_REITORIA = 11;
	public final static String RETORNADA_PRO_REITORIA_DESC = "Retornada pela Pró-Reitoria";
	
	/** Indica que a proposta esta esperando avaliação da clientela */
	public final static long PENDENTE_ANALISE_MERITO = 12;
	public final static String PENDENTE_ANALISE_MERITO_DESC = "Pendente Análise de Mérito";
	
	/** Indica que a situação está como homologada pela coordenação da área */
	public final static long ANALISADA_AREA_AVALIACAO = 13;
	public final static String ANALISADA_AREA_AVALIACAO_DESC = "Analisada pela Área de Avaliação";
	
	/** Indica que a situação está como pendente de homologação do CTC */
	public final static long PENDENTE_ANALISE_CTC = 14;
	public final static String PENDENTE_ANALISE_CTC_DESC = "Pendente Análise pelo CTC";
	
	/** Indica que foi solicitada a alteração da área de avaliação da proposta na etapa de triagem */
	public final static long MUDANCA_AREA_AVALIACAO = 15;
	public final static String MUDANCA_AREA_AVALIACAO_DESC = "Mudança de Área de Avaliação";
	
	/** Indica que a situação está recusada pela CAPES */
	public final static long RECUSADA_CAPES = 16;
	public final static String RECUSADA_CAPES_DESC = "Recusada pela CAPES";
	
	/** Indica que a proposta está pendente chancela do coordenador de área */
	public final static long PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO = 17;
	public final static String PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO_DESC = "Pendente Chancela do Coordenador de Área - Enquadramento";
	
	/** Indica que a situação está como homologada pelo CTC */
	public final static long ANALISADA_CTC = 18;
	public final static String ANALISADA_CTC_DESC = "Analisada pelo CTC";
	
	/** Indica que a proposta está em diligência */
	public final static long EM_DILIGENCIA = 19;
	public final static String EM_DILIGENCIA_DESC = "Em Diligência";
	
	/** Indica que a proposta saiu de diligência e pode ser reagendade em uma clientela de avaliação */
	public final static long PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA = 20;
	public final static String PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA_DESC = "Pendente Análise de Mérito após Diligência";
	
	/** Indica que foi solicitada a alteração da área de avaliação da proposta na etapa de avaliação */
	public final static long MUDANCAO_AREA_AVALIACAO_CTC = 21;
	public final static String MUDANCAO_AREA_AVALIACAO_CTC_DESC = "Mudança de Área de Avaliação - CTC";
	
	/** Indica que foi homologada a alteração da área de avaliação da proposta na etapa de avaliação */
	public final static long ANALISADA_MUDANCA_AREA_AVALIACAO = 22;
	public final static String ANALISADA_MUDANCA_AREA_AVALIACAO_DESC = "Analisada Mudança de Área de Avaliação";
	
	/** Indica que a situação está como solicitado reconsideração. */
	public final static long SOLICITADO_RECONSIDERACAO = 23;
	public static final String SOLICITADO_RECONSIDERACAO_DESC = "Solicitado Reconsideração";
	
	/** Indica que a situação está como recusada reconsideração pela pró-reitoria */
	public final static long RECUSADA_RECONSIDERACAO_PRO_REITORIA = 24;
	public static final String RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC = "Recusada Reconsideração pela Pró-Reitoria";
	
	/** Indica que a ficha está liberada para o coordenador de área informar um parecer adicional */
	public final static long EM_DILIGENCIA_A_AREA = 25;
	public final static String EM_DILIGENCIA_A_AREA_DESC = "Em Diligência à Área";
	
	/** Indica que a proposta saiu de diligência e pode ser reagendade em uma clientela de homologação do CTC */
	public final static long ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC = 26;
	public final static String ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC_DESC = "Analisada pelo Coordenador de Área para Reavaliação do CTC";
	
	/** Indica que a proposta foi incluida em uma clientela de avaliação da reconsideração*/
	public final static long PENDENTE_AVALIACAO_RECONSIDERACAO = 27;
	public final static String PENDENTE_AVALIACAO_RECONSIDERACAO_DESC = "Pendente Avaliação da Reconsideração";
	
	/** Indica que a situação está homologada reconsideração pelo pelo pró-reitor. */
	public final static long ANALISADA_RECONSIDERACAO_PRO_REITORIA = 28;
	public final static String ANALISADA_RECONSIDERACAO_PRO_REITORIA_DESC = "Homologada Reconsideração pela Pró-Reitoria";
	
	public final static long PROPOSTA_RECOMENDADA = 29;
	public final static String PROPOSTA_RECOMENDADA_DESC = "Proposta Recomendada";

	public final static long RECONSIDERACAO_ANALISADA_AREA = 30;
	public final static String RECONSIDERACAO_ANALISADA_AREA_DESC = "Reconsideração Analisada pela Área";
	
	public final static long ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO = 31;
	public final static String ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_DESC = "Analisada pelo Coordenador de Área para Reavaliação da Reconsideração";
	
	public final static long PENDENTE_ANALISE_RECONSIDERACAO_CTC = 32;
	public final static String PENDENTE_ANALISE_RECONSIDERACAO_CTC_DESC = "Pendente Análise da Reconsideração pelo CTC";
	
	public final static long RECONSIDERACAO_ANALISADA_CTC = 33;
	public final static String RECONSIDERACAO_ANALISADA_CTC_DESC = "Reconsideração Analisada pelo CTC-ES";
	
	public final static long ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_CTC = 34;
	public final static String ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_CTC_DESC = "Analisada pelo Coordenador de Área para Reavaliação da Reconsideração pelo CTC";
	
	public final static long PROPOSTA_NAO_RECOMENDADA = 35;
	public final static String PROPOSTA_NAO_RECOMENDADA_DESC = "Proposta Não Recomendada";
	
	public final static long RESULTADO_PUBLICADO_AVALIACAO = 36;
	public static final String RESULTADO_PUBLICADO_AVALIACAO_DESC = "Resultado Publicado - Avaliação";
	
	public final static long RESULTADO_PUBLICADO_RECONSIDERACAO = 38;
	public static final String RESULTADO_PUBLICADO_RECONSIDERACAO_DESC = "Resultado Publicado - Reconsideração";
	
	/** Indica que a proposta foi cancelada antes do fluxo ser concluído*/
	public final static long PROPOSTA_CANCELADA = 40;
	public final static String PROPOSTA_CANCELADA_DESC = "Proposta Cancelada";
	
	public final static long PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO = 42;
	public final static String PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO_DESC = "Prazo de Resposta da Diligência Técnica Expirado";
	
	public final static long ANALISE_AREA_ESTORNADA = 43;
	public final static String ANALISE_AREA_ESTORNADA_DESC = "Análise da Área Estornada";
	
	public final static long ANALISE_CTC_ESTORNADA = 44;
	public final static String ANALISE_CTC_ESTORNADA_DESC = "Análise do CTC Estornada";
	
	public final static long ANALISE_RECONSIDERACAO_ESTORNADA = 45;
	public final static String ANALISE_RECONSIDERACAO_ESTORNADA_DESC = "Análise da Reconsideração Estornada";
	
	public final static long ANALISE_RECONSIDERACAO_CTC_ESTORNADA = 44;
	public final static String ANALISE_RECONSIDERACAO_CTC_ESTORNADA_DESC = "Análise da Reconsideração do CTC Estornada";
	
	public final static long RETORNADA_RECONSIDERACAO_PRO_REITORIA = 47;
	public final static String RETORNADA_RECONSIDERACAO_PRO_REITORIA_DESC = "Retornada Reconsideração pela Pró-Reitoria";
	
	public final static long ESTORNADA_ANALISE_TECNICA = 48;
	public final static String ESTORNADA_ANALISE_TECNICA_DESC = "Proposta estornada para o Proponente";
	
	public final static long PROPOSTA_SOLICITADA_CANCELAMENTO = 49;
	public final static String PROPOSTA_SOLICITADA_CANCELAMENTO_DESC = "Solicitado Cancelamento";
	
	public final static long EM_ANALISE_MERITO = 50;
	public final static String EM_ANALISE_MERITO_DESC = "Em Análise de Mérito";
	
	public final static long RECUSADA_ADMISSIBILIDADE = 51;
	public final static String RECUSADA_ADMISSIBILIDADE_DESC = "Proposta Não Atende a Admissibilidade";

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_tp_situacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_tp_situacao")
	private long id;
	
	/** Representa o nome da proposta do tipo de situação */
	@Column(name="nm_prop_tp_situacao")
	private String nome;
	
	/** Indica se a proposta está visível */
	@Column(name="IN_VISIVEL")
	private boolean visivel;
	
	/** Indica a data da exlusão da proposta */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_exclusao")
	private Date dataExclusao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Constutor
	 */
	public TipoSituacaoProposta(){
		
	}
	
	public TipoSituacaoProposta(long id){
		this.id = id;
	}
	
	public TipoSituacaoProposta(long id, String nome) {
		super();
		this.id = id;
		this.nome = nome;
	}

	public long getId() {
		return id;
	}
	
	public void setId(long id) {
		this.id = id;
	}
	
	public String getNome() {
		return nome;
	}
	
	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public Date getDataExclusao() {
		return dataExclusao;
	}
	
	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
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
	
	public boolean isVisivel() {
		return visivel;
	}
	
	public void setVisivel(boolean visivel) {
		this.visivel = visivel;
	}

	/**
	 * Retorna os tipos de permissões de acesso
	 * 
	 * @return
	 */
	public static List<Long> getPermissoesAcesso(){
		List<Long> lista = new ArrayList<Long>();
		
		lista.add(VALIDADO_TECNICAMENTE);
		lista.add(VALIDADO_TECNICAMENTE_PENDENCIAS);
		lista.add(PENDENTE_ENQUADRAMENTO_AREA);
		lista.add(ENQUADRAMENTO_REALIZADO);
		
		return lista;
	}
	
	/**
	 * Retorna os tipos de permissões baseado na Etapa de Avaliação
	 * 
	 * @return
	 */
	public static List<Long> getPermissoesAcessoEtapaAvaliacao(){
		List<Long> lista = new ArrayList<Long>();
		
		lista.add(ENVIADA);
		lista.add(HOMOLOGADA_PRO_REITOR);
		lista.add(VALIDADO_TECNICAMENTE);
		lista.add(VALIDADO_TECNICAMENTE_PENDENCIAS);
		lista.add(PENDENTE_ANALISE_MERITO);
		lista.add(PENDENTE_ENQUADRAMENTO_AREA);
		lista.add(ENQUADRAMENTO_REALIZADO);
		
		return lista;
	}
	
	/**
	 * Retorna os tipos de permissões baseado na Etapa de Avaliação
	 * 
	 * @return
	 */
	public static List<TipoSituacaoProposta> getSituacoesNaoEncaminhadas(){
		List<TipoSituacaoProposta> lista = new ArrayList<TipoSituacaoProposta>();
		
		lista.add(new TipoSituacaoProposta(TipoSituacaoProposta.EM_PREENCHIMENTO));
		lista.add(new TipoSituacaoProposta(TipoSituacaoProposta.ENVIADA));
		
		return lista;
	}
	
	public static List<TipoSituacaoProposta> getSituacoesReconsideracao(){
		List<TipoSituacaoProposta> lista = new ArrayList<TipoSituacaoProposta>();
		
		lista.add(new TipoSituacaoProposta(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO, "Solicitado Reconsideração"));
		lista.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA, "Homologada Reconsideração pela Pró-Reitoria"));
		lista.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, "Recusada Reconsideração pela Pró-Reitoria"));
		lista.add(new TipoSituacaoProposta(TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA, "Retornada Reconsideração pela Pró-Reitoria"));
		
		return lista;
	}
	
	public List<Long> getTipoSituacaoEnvioEmailCoordenador(){
		List<Long> lista = new ArrayList<Long>();
		
		lista.add(EM_PREENCHIMENTO);
		lista.add(ENVIADA);
		lista.add(HOMOLOGADA_PRO_REITOR);
		lista.add(PROPOSTA_CANCELADA);
//		lista.add(PROPOSTA_SOLICITADA_CANCELAMENTO);
		lista.add(EM_DILIGENCIA_TECNICA);
		lista.add(RETORNADA_PRO_REITORIA);
		lista.add(SOLICITADO_RECONSIDERACAO);
		lista.add(RECUSADA_RECONSIDERACAO_PRO_REITORIA);
		lista.add(PROPOSTA_RECOMENDADA);
		lista.add(PROPOSTA_NAO_RECOMENDADA);
		lista.add(ESTORNADA_ANALISE_TECNICA);
		
		return lista;
	}
	
	public boolean isEmPreenchimento(){
		return id == EM_PREENCHIMENTO;
	}
	
	public boolean isEnviada(){
		return id == ENVIADA;
	}
	
	public boolean isRetornadaProReitoria(){
		return id == RETORNADA_PRO_REITORIA;
	}
	
	public boolean isRetornadaReconsideracaoProReitoria(){
		return id == RETORNADA_RECONSIDERACAO_PRO_REITORIA;
	}
	
	public boolean isValidadoTecnicamente(){
		return id == VALIDADO_TECNICAMENTE;
	}
	
	public boolean isValidadoTecnicamentePendencias(){
		return id == VALIDADO_TECNICAMENTE_PENDENCIAS;
	}
	
	public boolean isPendenteEnquadramentoArea(){
		return id == PENDENTE_ENQUADRAMENTO_AREA;
	}
	
	public boolean isPendenteChancelaEnquadramento(){
		return id == PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO;
	}

	public boolean isEmDiligenciaTecnica(){
		return id == EM_DILIGENCIA_TECNICA;
	}
	
	public boolean isAnalisadaCtc(){
		return id == ANALISADA_CTC;
	}	

	public boolean isEmDiligencia() {
		return id == EM_DILIGENCIA;
	}
	
	public boolean isEnquadramentoRealizado(){
		return id == ENQUADRAMENTO_REALIZADO;
	}
	
	public boolean isPendenteAnaliseMerito() {
		return id == PENDENTE_ANALISE_MERITO;
	}
	
	public boolean isPendenteAnaliseCtc() {
		return id == PENDENTE_ANALISE_CTC;
	}

	public boolean isAnalisadaAreaAvaliacao() {
		return id == ANALISADA_AREA_AVALIACAO;
	}
	
	public boolean isAnalisadaMudancaAreaAvaliacao(){
		return id == ANALISADA_MUDANCA_AREA_AVALIACAO;
	}
	
	public boolean isPendenteAnaliseMeritoAposDiligencia(){
		return id == PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA;
	}
	
	public boolean isAnalisadaCoordenadorAreaReavaliacaoCTC(){
		return id == ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC;
	}
	
	public boolean isSolicitadoReconsideracao(){
		return id == SOLICITADO_RECONSIDERACAO;
	}
	
	public boolean isPropostaSolicitadaCancelamento(){
		return id == PROPOSTA_SOLICITADA_CANCELAMENTO;
	}
	
	public boolean isRecusadaReconsideracaoProReitoria(){
		return id == RECUSADA_RECONSIDERACAO_PRO_REITORIA;
	}
	
	public boolean isAnalisadaReconsideracaoProReitoria(){
		return id == ANALISADA_RECONSIDERACAO_PRO_REITORIA;
	}
	
	public boolean isPendenteAvaliacaoReconsideracao(){
		return id == PENDENTE_AVALIACAO_RECONSIDERACAO;
	}
	
	public boolean isAnalisadaCoordenadorAreaReavaliacaoReconsideracao(){
		return id == ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO;
	}
	
	public boolean isReconsideracaoAnalisadaArea(){
		return id == RECONSIDERACAO_ANALISADA_AREA;
	}
	
	public boolean isAnalisadaCoordAreaReavaliacaoReconsideracaoCTC(){
		return id == ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_CTC;
	}
	
	public boolean isPendenteAnaliseReconsideracaoCTC(){
		return id == PENDENTE_ANALISE_RECONSIDERACAO_CTC;
	}
	
	public boolean isReconsideracaoAnalisadaCTC(){
		return id == RECONSIDERACAO_ANALISADA_CTC;
	}
	
	public boolean isPropostaRecomendada(){
		return id == PROPOSTA_RECOMENDADA;
	}
	
	public boolean isPropostaCancelada(){
		return id == PROPOSTA_CANCELADA;
	}
	
	public boolean isHomologadaPelaProReitoria(){
		return id == HOMOLOGADA_PRO_REITOR;
	}
	
	public boolean isPrazoRespostaDiligenciaTecnicaExpirado(){
		return id == PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO;
	}
	
	public boolean isResultadoPublicadoAnalise() {
		return id == RESULTADO_PUBLICADO_AVALIACAO;
	}
	
	public boolean isResultadoPublicadoReconsideracao() {
		return id == RESULTADO_PUBLICADO_RECONSIDERACAO;
	}
	
	public boolean isResultadoPublicado() {
		return id == RESULTADO_PUBLICADO_AVALIACAO || id == RESULTADO_PUBLICADO_RECONSIDERACAO;
	}
	
	public boolean isAnaliseAreaEstornada() {
		return id == ANALISE_AREA_ESTORNADA;
	}
	
	public boolean isAnaliseReconsideracaoEstornada() {
		return id == ANALISE_RECONSIDERACAO_ESTORNADA;
	}
	
	public boolean isAnaliseCTCEstornada() {
		return id == ANALISE_CTC_ESTORNADA;
	}
	
	public boolean isAnaliseReconsideracaoCTCEstornada() {
		return id == ANALISE_RECONSIDERACAO_CTC_ESTORNADA;
	}
	
	public boolean isEstornadaAnalise() {
		return id == ESTORNADA_ANALISE_TECNICA;
	}
	
	public boolean isEmAnaliseMerito() {
		return id == EM_ANALISE_MERITO;
	}
	
	public boolean isRecusadaAdmissibilidade() {
		return id == RECUSADA_ADMISSIBILIDADE;
	}
	
	public boolean isSituacaoVisivelProReitor(){
		return isEnviada() || isSolicitadoReconsideracao();
	}
	
	public boolean isPermiteAlterar() {
		return isEmPreenchimento() || isRetornadaProReitoria() || isEmDiligenciaTecnica() || isEstornadaAnalise();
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
		
		if(obj instanceof TipoSituacaoProposta){
			if(this.getId() != 0)
				return ((TipoSituacaoProposta)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int compareTo(TipoSituacaoProposta o) {
		return o.getNome().compareToIgnoreCase(this.nome);
	}
	
	@Override
	public String toString() {
		if(ValidatorUtil.isNotEmpty(nome))
			return nome;
		else return "";
	}

	@Override
	public long ANALISADA_CTC() {
		return ANALISADA_CTC;
	}

	@Override
	public long RECONSIDERACAO_ANALISADA_CTC() {
		return RECONSIDERACAO_ANALISADA_CTC;
	}
	
	public static TipoSituacaoProposta novaValidadaTecnicamente(){
		return new TipoSituacaoProposta(VALIDADO_TECNICAMENTE, VALIDADO_TECNICAMENTE_DESC);
	}
	
	public static TipoSituacaoProposta novaValidadaTecnicamentePendencia(){
		return new TipoSituacaoProposta(VALIDADO_TECNICAMENTE_PENDENCIAS, VALIDADO_TECNICAMENTE_PENDENCIAS_DESC);
	}
	
	public static TipoSituacaoProposta novaHomologadaProReitor(){
		return new TipoSituacaoProposta(HOMOLOGADA_PRO_REITOR, HOMOLOGADA_PRO_REITOR_DESC);
	}
}