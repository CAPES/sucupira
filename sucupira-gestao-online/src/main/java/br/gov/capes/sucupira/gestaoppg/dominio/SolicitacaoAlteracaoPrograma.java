package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;

/**
 * Representa uma solicitação de alteração de programa.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="sol_alteracao_programa", schema="ppg_gestao")
public class SolicitacaoAlteracaoPrograma implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_sol_alteracao_programa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_solicitacao_alt_programa")
	private long id;
	
	/** Representa a solicitação de um coordenador de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao")
	private SolicitacaoCoordenador solicitacao;
	
	/** Representa um programa de pós-graduação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa o nome do antigo programa */
	@Column(name="NM_PROGRAMA_ORIGEM")
	private String nomeAntigoPrograma;
	
	/** Representa o nome do novo programa solicitado */
	@Column(name="NM_PROGRAMA_DESTINO")
	private String nomeNovoPrograma;
	
	/** Representa a área do antigo programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_AREA_CONHECIMENTO_ATUAL")
	private AreaConhecimento areaAntiga;
	
	/** Representa a área do novo programa solicitado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_AREA_CONHECIMENTO_NOVA")
	private AreaConhecimento novaAreaConhecimento;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_MODALIDADE_ORIGEM")
	private ProgramaModalidade modalidadeOrigem;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_MODALIDADE_DESTINO")
	private ProgramaModalidade modalidadeDestino;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_MODALIDADE_ENSINO_DESTINO")
	private ModalidadeEnsino modalidadeEnsinoDestino;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_MODALIDADE_ENSINO_ORIGEM")
	private ModalidadeEnsino modalidadeEnsinoOrigem;
	
	@Column(name = "IN_MUDANCA_MODALIDADE_ENSINO")
	private boolean isMundancaModalidadeEnsino;
	
	@Transient
	private boolean isMudancaModalidade;
	
	@Transient
	private AreaAvaliacao areaAvaliacaoOrigem;
	
	@Transient
	private AreaAvaliacao areaAvaliacaoDestino;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public String getNomeNovoPrograma() {
		return nomeNovoPrograma;
	}

	public void setNomeNovoPrograma(String nomeNovoPrograma) {
		this.nomeNovoPrograma = nomeNovoPrograma;
	}

	public AreaConhecimento getNovaAreaConhecimento() {
		return novaAreaConhecimento;
	}

	public void setNovaAreaConhecimento(AreaConhecimento novaAreaConhecimento) {
		this.novaAreaConhecimento = novaAreaConhecimento;
	}

	public AreaConhecimento getAreaAntiga() {
		return areaAntiga;
	}

	public void setAreaAntiga(AreaConhecimento areaAntiga) {
		this.areaAntiga = areaAntiga;
	}

	public String getNomeAntigoPrograma() {
		return nomeAntigoPrograma;
	}

	public void setNomeAntigoPrograma(String nomeAntigoPrograma) {
		this.nomeAntigoPrograma = nomeAntigoPrograma;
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

	public ProgramaModalidade getModalidadeOrigem() {
		return modalidadeOrigem;
	}

	public void setModalidadeOrigem(ProgramaModalidade modalidadeOrigem) {
		this.modalidadeOrigem = modalidadeOrigem;
	}

	public ProgramaModalidade getModalidadeDestino() {
		return modalidadeDestino;
	}

	public void setModalidadeDestino(ProgramaModalidade modalidadeDestino) {
		this.modalidadeDestino = modalidadeDestino;
	}

	public ModalidadeEnsino getModalidadeEnsinoOrigem() {
		return modalidadeEnsinoOrigem;
	}

	public void setModalidadeEnsinoOrigem(ModalidadeEnsino modalidadeEnsinoOrigem) {
		this.modalidadeEnsinoOrigem = modalidadeEnsinoOrigem;
	}

	public ModalidadeEnsino getModalidadeEnsinoDestino() {
		return modalidadeEnsinoDestino;
	}

	public void setModalidadeEnsinoDestino(ModalidadeEnsino modalidadeEnsinoDestino) {
		this.modalidadeEnsinoDestino = modalidadeEnsinoDestino;
	}

	public boolean isMundancaModalidadeEnsino() {
		return isMundancaModalidadeEnsino;
	}

	public void setMundancaModalidadeEnsino(boolean isMundancaModalidadeEnsino) {
		this.isMundancaModalidadeEnsino = isMundancaModalidadeEnsino;
	}

	public boolean isMudancaModalidade() {
		return isMudancaModalidade;
	}

	public void setMudancaModalidade(boolean isMudancaModalidade) {
		this.isMudancaModalidade = isMudancaModalidade;
	}
	
	public AreaAvaliacao getAreaAvaliacaoOrigem() {
		return areaAvaliacaoOrigem;
	}

	public void setAreaAvaliacaoOrigem(AreaAvaliacao areaAvaliacaoOrigem) {
		this.areaAvaliacaoOrigem = areaAvaliacaoOrigem;
	}

	public AreaAvaliacao getAreaAvaliacaoDestino() {
		return areaAvaliacaoDestino;
	}

	public void setAreaAvaliacaoDestino(AreaAvaliacao areaAvaliacaoDestino) {
		this.areaAvaliacaoDestino = areaAvaliacaoDestino;
	}

}
