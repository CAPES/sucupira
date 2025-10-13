package br.gov.capes.sucupira.minter_dinter.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa o tipo da situação do Projeto Minter/Dinter
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="prop_tp_situacao", schema="ppg_minter_dinter")
public class TipoSituacaoProjeto implements PersistDBLog, Comparable<TipoSituacaoProjeto>{
	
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
	
	/** Indica que a proposta saiu de diligência e pode ser reagendade em uma clientela de homologação do CTC */
	public final static long ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC = 26;
	
	/** Indica que a proposta foi incluida em uma clientela de avaliação da reconsideração*/
	public final static long PENDENTE_AVALIACAO_RECONSIDERACAO = 27;
	public final static String PENDENTE_AVALIACAO_RECONSIDERACAO_DESC = "Pendente de Reconsideração de Avaliação";
	
	/** Indica que a situação está homologada reconsideração pelo pelo pró-reitor. */
	public final static long ANALISADA_RECONSIDERACAO_PRO_REITORIA = 28;
	public final static String ANALISADA_RECONSIDERACAO_PRO_REITORIA_DESC = "Analisada Reconsideração pela Pró-Reitoria";
	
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
	
	/** Indica que o projeto minter/dinter está pendente de homologação pelo coordenador do programa promotor */
	public final static long PENDENTE_COORDENADOR_PROGRAMA = 37;
	public final static String PENDENTE_COORDENADOR_PROGRAMA_DESC = "Pendente de Avaliação do Coordenador de Programa";
	
	/** Indica que o projeto foi criado, mas ainda não começou a ser preenchido */
	public final static long PROJETO_CRIADO = 39;
	public final static String PROJETO_CRIADO_DESC = "Projeto Cadastrado";
	
	/** Indica que a proposta foi cancelada antes do fluxo ser concluído*/
	public final static long PROPOSTA_CANCELADA = 40;
	public final static String PROPOSTA_CANCELADA_DESC = "Proposta Cancelada";
	
	/** Indica que o projeto foi recomendado e o programa Minter/Dinter foi criado */
	public final static long PROJETO_RECOMENDADO = 41;
	public final static String PROJETO_RECOMENDADO_DESC = "Projeto Recomendado";
	
	public final static long PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO = 42;
	public final static String PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO_DESC = "Prazo de Resposta da Diligência Técnica Expirado";
	
	/** Indica que a avaliação do projeto sofreu estorno */
	public final static long ANALISE_AREA_ESTORNADA = 43;
	public final static String ANALISE_AREA_ESTORNADA_DESC = "Análise da Área Estornada";
	
	/** Indica que a reconsideração do projeto sofreu estorno*/
	public final static long ANALISE_RECONSIDERACAO_ESTORNADA = 44;
	public final static String ANALISE_RECONSIDERACAO_ESTORNADA_DESC = "Análise da Reconsideração Estornada";
	
	public final static long EM_DILIGENCIA_DOCUMENTAL = 45;
	public final static String EM_DILIGENCIA_DOCUMENTAL_DESC = "Em Diligência Documental";
	
	public final static long DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA = 46;
	public final static String DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA_DESC = "Diligência Documental Enviada Para a Pró-Reitoria";
	
	public final static long DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA = 47;
	public final static String DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA_DESC = "Diligência Documental Homologada Pelo Pró-Reitor";
	
	public final static long PRAZO_RESPOSTA_DILIGENCIA_DOCUMENTAL_EXPIRADO = 48;
	public final static String PRAZO_RESPOSTA_DILIGENCIA_DOCUMENTAL_EXPIRADO_DESC = "Prazo de Resposta da Diligência Documental Expirado";
	
	public final static long DILIGENCIA_DOCUMENTAL_RETORNADA= 49;
	public final static String DILIGENCIA_DOCUMENTAL_RETORNADA_DESC= "Diligência Documental Retornada Pelo Pró-Reitor";

	public final static long DILIGENCIA_TECNICA_JUSTIFICATIVA_CRIACAO = 50;
	public final static String DILIGENCIA_TECNICA_JUSTIFICATIVA_CRIACAO_DESC= "Diligência Técnica Criação";

	public final static long DILIGENCIA_TECNICA_JUSTIFICATIVA_RESPOSTA = 51;
	public final static String DILIGENCIA_TECNICA_JUSTIFICATIVA_RESPOSTA_DESC= "Diligência Técnica Resposta";
	
	public final static long DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_CRIACAO = 52;
	public final static String DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_CRIACAO_DESC= "Diligência Documental Criação";

	public final static long DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_RESPOSTA = 53;
	public final static String DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_RESPOSTA_DESC= "Diligência Documental Resposta";
	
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
	public TipoSituacaoProjeto(){
		
	}
	
	public TipoSituacaoProjeto(long id){
		this.id = id;
	}
	
	public TipoSituacaoProjeto(long id, String nome) {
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
	
	public static List<TipoSituacaoProjeto> getSituacoesReconsideracao(){
		List<TipoSituacaoProjeto> lista = new ArrayList<TipoSituacaoProjeto>();
		
		lista.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.SOLICITADO_RECONSIDERACAO, "Solicitado Reconsideração"));
		lista.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA, "Homologada Reconsideração pela Pró-Reitoria"));
		lista.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.RECUSADA_RECONSIDERACAO_PRO_REITORIA, "Recusada Reconsideração pela Pró-Reitoria"));
		
		return lista;
	}

    public static TipoSituacaoProjeto getCancelamento() {
        TipoSituacaoProjeto tipoSituacaoProjeto = new TipoSituacaoProjeto(TipoSituacaoProjeto.PROPOSTA_CANCELADA, "Proposta Cancelada");
        return tipoSituacaoProjeto;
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
	
	public boolean isProjetoRecomendado(){
		return id == PROJETO_RECOMENDADO;
	}
	
	public boolean isResultadoPublicado() {
		return id == RESULTADO_PUBLICADO_AVALIACAO || id == RESULTADO_PUBLICADO_RECONSIDERACAO;
	}
	
	public boolean isPendenteCoordenadorPrograma() {
		return id == PENDENTE_COORDENADOR_PROGRAMA;
	}
	
	public boolean isProjetoCriado() {
		return id == PROJETO_CRIADO;
	}
	
	public boolean isAnaliseAreaEstornada() {
		return id == ANALISE_AREA_ESTORNADA;
	}
	
	public boolean isAnaliseReconsideracaoEstornada() {
		return id == ANALISE_RECONSIDERACAO_ESTORNADA;
	}
	
	public boolean isEmDiligenciaDocumental() {
		return id == EM_DILIGENCIA_DOCUMENTAL;
	}
	
	public boolean isDiligenciaDocumentalEnviadaProReitoria() {
		return id == DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA;
	}
	
	public boolean isDiligenciaDocumentalHomologadaProReitoria() {
		return id == DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA;
	}
	
	public boolean isPrazoRespostaDiligenciaDocumentalExpirado() {
		return id == ANALISE_RECONSIDERACAO_ESTORNADA;
	}
	
	public boolean isDiligenciaDocumentalRetornada() {
		return id == DILIGENCIA_DOCUMENTAL_RETORNADA;
	}

	public boolean isDiligenciaTecnicaCriada() {
		return id == DILIGENCIA_TECNICA_JUSTIFICATIVA_CRIACAO;
	}

	public boolean isDiligenciaTecnicaResposta() {
		return id == DILIGENCIA_TECNICA_JUSTIFICATIVA_RESPOSTA;
	}
	
	public boolean isDiligenciaDocumentalCriada() {
		return id == DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_CRIACAO;
	}

	public boolean isDiligenciaDocumentalResposta() {
		return id == DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_RESPOSTA;
	}
	
	public boolean isSituacaoVisivelProReitor(){
		return isEnviada() || isSolicitadoReconsideracao();
	}

	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TipoSituacaoProjeto){
			if(this.getId() != 0)
				return ((TipoSituacaoProjeto)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int compareTo(TipoSituacaoProjeto o) {
		return o.getNome().compareToIgnoreCase(this.nome);
	}
	
	@Override
	public String toString() {
		if(ValidatorUtil.isNotEmpty(nome))
			return nome;
		else return "";
	}
	
}