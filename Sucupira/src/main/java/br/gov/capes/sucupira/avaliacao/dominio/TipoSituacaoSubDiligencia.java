package br.gov.capes.sucupira.avaliacao.dominio;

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

import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoSituacaoSubDiligenciaAdapter;

/**
 * Representa o tipo de situação de uma diligência
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="tp_situacao_sub_diligencia", schema="ppg_avaliacao")
public class TipoSituacaoSubDiligencia implements TipoSituacaoSubDiligenciaAdapter{
	
	/** Indica os tipos de situações de diligência */
	public static final long ENVIADA = 1;
	public static final long PENDENTE_HOMOLOGACAO_PROREITOR = 2;
	public static final long PENDENTE_HOMOLOGACAO_COORD_AREA = 3;
	public static final long HOMOLOGADO_COORD_AREA = 4;
	public static final long AGUARDANDO_DEFINICAO_DATA_VISITA = 5;
	public static final long RETORNADO_PRO_REITOR = 6;
	public static final long PENDENTE_ANALISE_CAPES = 7;
	public static final long SOLICITACAO_APROVADO_CAPES = 8;
	public static final long SOLICITACAO_RECUSADO_CAPES = 9;
	public static final long SOLICITACAO_RETORNADO_CAPES = 10;
	public static final long AGUARDANDO_RELATORIO_CONSULTOR = 11;
	public static final long DESACORDO_DATA_VISITA = 12;
	public static final long PENDENTE_ANALISE_COORD_AREA = 13;
	public static final long SOLICITACAO_RECUSADA_COORD_AREA = 14;
	public static final long DILIGENCIA_A_COMISSAO_RESPONDIDA = 15;
	public static final long SOLICITACAO_RETORNADO_COORD_AREA = 16;
	public static final long PRAZO_DE_RESPOSTA_EXPIRADO = 17;
	public static final long RETORNADA_COORD_AREA = 18;
	public static final long PENDENTE_ANALISE_CAPES_RELATORIO = 19;
	public static final long DILIGENCIA_RESPONDIDA = 20;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_tp_situacao_sub_diligencia", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tp_situacao_sub_diligencia")
	private long id;
	
	/** Nome da sub diligência */
	@Column(name="nm_tp_situacao_sub_diligencia")
	private String nome;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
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
	
	public boolean isEnviada(){
		return id == ENVIADA;
	}
	
	public boolean isRetornadaProReitor(){
		return id == RETORNADO_PRO_REITOR;
	}
	
	public boolean isPendenteHomologacaoProReitor(){
		return id == PENDENTE_HOMOLOGACAO_PROREITOR;
	}
	
	public boolean isPendenteHomologacaoCoordenador(){
		return id == PENDENTE_HOMOLOGACAO_COORD_AREA;
	}
	
	public boolean isHomologadoCoordenadorArea(){
		return id == HOMOLOGADO_COORD_AREA;
	}
	
	public boolean isAguardandoDefinicaoDataVisita(){
		return id == AGUARDANDO_DEFINICAO_DATA_VISITA;
	}
	
	public boolean isPendenteAnalise(){
		return id == PENDENTE_ANALISE_CAPES;
	}
	
	public boolean isSolicitacaoAprovadaCapes(){
		return id == SOLICITACAO_APROVADO_CAPES;
	}

	public boolean isSolicitacaoRecusadaCapes(){
		return id == SOLICITACAO_RECUSADO_CAPES;
	}

	public boolean isSolicitacaoRecusadaCoordArea(){
		return id == SOLICITACAO_RECUSADA_COORD_AREA;
	}
	
	public boolean isSolicitacaoRetornadaCapes(){
		return id == SOLICITACAO_RETORNADO_CAPES;
	}
	
	public boolean isAguardadoRelatorio(){
		return id == AGUARDANDO_RELATORIO_CONSULTOR;
	}
	
	public boolean isDesacordoDataVisita(){
		return id == DESACORDO_DATA_VISITA;
	}
	
	public boolean isRecusada(){
		return isSolicitacaoRecusadaCapes() || isSolicitacaoRecusadaCoordArea();
	}
	
	public boolean isSolicitacaoRetornadaCoordenadorArea(){
		return id == SOLICITACAO_RETORNADO_COORD_AREA;
	}
	
	public boolean isPrazoRespostaExpirado(){
		return id == PRAZO_DE_RESPOSTA_EXPIRADO;
	}
	
	public boolean isRetornadaCoordArea(){
		return id == RETORNADA_COORD_AREA;
	}
	
	public boolean isPendenteAnaliseCapesRelatorio(){
		return id == PENDENTE_ANALISE_CAPES_RELATORIO;
	}
	
	public boolean isDiligenciaComissaoRespondida(){
		return id == DILIGENCIA_A_COMISSAO_RESPONDIDA;
	}
	
	public boolean isDiligenciaRespondida(){
		return id == DILIGENCIA_RESPONDIDA;
	}
	
	/**
	 * Verifica se é permitido o envio de email ao coordenador do programa
	 * 
	 * @return
	 */
	public boolean permiteEnvioEmailCoordenadorPPG(){
		return (isRetornadaProReitor() || isAguardandoDefinicaoDataVisita() || isPendenteHomologacaoCoordenador() || isPendenteHomologacaoProReitor());
	}
	
	/**
	 * Verifica a aprovação da Diligência
	 * 
	 * @return
	 */
	public boolean isDiligenciaAprovada(){
		return (isSolicitacaoAprovadaCapes() || isRetornadaProReitor() 
				|| isAguardandoDefinicaoDataVisita() || isEnviada() 
				|| isPendenteHomologacaoCoordenador() || isPendenteHomologacaoProReitor() 
				|| isAguardadoRelatorio() || isDesacordoDataVisita()
				|| isHomologadoCoordenadorArea());
	}
	
	/**
	 * Retorna a situação de Diligência de acorodo com o coordenador de programa
	 * 
	 * @return
	 */
	public static List<Long> getSituacoesDisponivelCoordenadorPPG(){
		final List<Long> situacoes = new ArrayList<Long>();
		situacoes.add(SOLICITACAO_APROVADO_CAPES);
		situacoes.add(ENVIADA);
		situacoes.add(HOMOLOGADO_COORD_AREA);
		situacoes.add(AGUARDANDO_DEFINICAO_DATA_VISITA);
		situacoes.add(AGUARDANDO_RELATORIO_CONSULTOR);
		situacoes.add(PENDENTE_HOMOLOGACAO_COORD_AREA);
		situacoes.add(PENDENTE_HOMOLOGACAO_PROREITOR);
		situacoes.add(RETORNADO_PRO_REITOR);
		situacoes.add(DESACORDO_DATA_VISITA);
		situacoes.add(DILIGENCIA_A_COMISSAO_RESPONDIDA);
		situacoes.add(DILIGENCIA_RESPONDIDA);
		return situacoes;
	}
	
	/**
	 * Verifica se a Diligência foi finilizada
	 * 
	 * @return
	 */
	public boolean isDiligenciaFinalizadas(){
		return (isRecusada() || isHomologadoCoordenadorArea() || isDiligenciaComissaoRespondida());
	}

	@Override
	public long subDiligenciaEnviada() {
		return ENVIADA;
	}

	@Override
	public long pendenteHomologacaoProReitor() {
		return PENDENTE_HOMOLOGACAO_PROREITOR;
	}

	@Override
	public long pendenteHomCoordArea() {
		return PENDENTE_HOMOLOGACAO_COORD_AREA;
	}

	@Override
	public long homologadoCoordArea() {
		return HOMOLOGADO_COORD_AREA;
	}

	@Override
	public long aguardandoDefinicaoDataVisita() {
		return AGUARDANDO_DEFINICAO_DATA_VISITA;
	}

	@Override
	public long retornadoProReitor() {
		return RETORNADO_PRO_REITOR;
	}

	@Override
	public long pendenteAnaliseCapes() {
		return PENDENTE_ANALISE_CAPES;
	}

	@Override
	public long solicitacaoAprovadaCapes() {
		return SOLICITACAO_APROVADO_CAPES;
	}

	@Override
	public long solicitacaoRecusadaCapes() {
		return SOLICITACAO_RECUSADO_CAPES;
	}

	@Override
	public long solicitacaoRetornadaCapes() {
		return SOLICITACAO_RETORNADO_CAPES;
	}

	@Override
	public long aguardandoRelatorioConsultor() {
		return AGUARDANDO_RELATORIO_CONSULTOR;
	}

	@Override
	public long desacordoDataVisita() {
		return DESACORDO_DATA_VISITA;
	}

	@Override
	public long pendenteAnaliseCoordArea() {
		return PENDENTE_ANALISE_COORD_AREA;
	}

	@Override
	public long solicitacaoRecusadaPeloCoordArea() {
		return SOLICITACAO_RECUSADA_COORD_AREA;
	}

	@Override
	public long diligenciaComissaoRespondida() {
		return DILIGENCIA_A_COMISSAO_RESPONDIDA;
	}

	@Override
	public long solicitacaoRetornadaCoordArea() {
		return SOLICITACAO_RETORNADO_COORD_AREA;
	}

	@Override
	public long prazoDeRespostaExpirado() {
		return PRAZO_DE_RESPOSTA_EXPIRADO;
	}

	@Override
	public long retornadaCoordArea() {
		return RETORNADA_COORD_AREA;
	}

	@Override
	public long pendenteAnaliseCapesRelatorio() {
		return PENDENTE_ANALISE_CAPES_RELATORIO;
	}
}