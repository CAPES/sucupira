package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Collection;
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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa as solicitações do programa formento externo
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="SOL_PROGRAMA_FOMENTO_EXTERNO",schema="PPG_GESTAO")
public class SolicitacaoProgramaFomentoExterno implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_GESTAO.sq_sol_programa_fomento_extern", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SOL_PROG_FOMENTO_EXTERNO")
	private long id;
	
	/** Associa a Solicitacao do Coordenador com a Solicitação de Programa 
	 * de Fomento Externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao")
	private SolicitacaoCoordenador solicitacao;
	
	/** Associa o Financiador com a Solicitação do Programa de Fomento Externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_agencia_fomento")
	private Financiador financiador;
	
	/** Nome do Programa de FOmento Externo */
	@Column(name="nm_programa_externo")
	private String nmProgramaExterno;
	
	/** Programa Externo */
	@Column(name="sg_programa_externo")
	private String sgProgramaExterno;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que indica observações */
	@Transient
	private String observacao;
	
	/** Transient que representa uma coleção de interessados na solicitação */
	@Transient
	private Collection<InteressadoSolicitacao> interessados;
	
	/** Transient que representa os usuários interessados na solicitação */
	@Transient
	private Collection<InteressadoSolicitacao> programasInteressados;
	
	@Transient
	private Collection<InteressadoSolicitacao> instituicoesInteressadas;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmProgramaExterno() {
		return nmProgramaExterno;
	}

	public void setNmProgramaExterno(String nmProgramaExterno) {
		this.nmProgramaExterno = nmProgramaExterno;
	}

	public String getSgProgramaExterno() {
		return sgProgramaExterno;
	}

	public void setSgProgramaExterno(String sgProgramaExterno) {
		this.sgProgramaExterno = sgProgramaExterno;
	}

	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
	}

	public Financiador getFinanciador() {
		return financiador;
	}

	public void setFinanciador(Financiador financiador) {
		this.financiador = financiador;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

	public Collection<InteressadoSolicitacao> getInteressados() {
		return interessados;
	}

	public void setInteressados(Collection<InteressadoSolicitacao> interessados) {
		this.interessados = interessados;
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

	public Collection<InteressadoSolicitacao> getProgramasInteressados() {
		return programasInteressados;
	}

	public void setProgramasInteressados(
			Collection<InteressadoSolicitacao> programasInteressados) {
		this.programasInteressados = programasInteressados;
	}

	public Collection<InteressadoSolicitacao> getInstituicoesInteressadas() {
		return instituicoesInteressadas;
	}

	public void setInstituicoesInteressadas(
			Collection<InteressadoSolicitacao> instituicoesInteressadas) {
		this.instituicoesInteressadas = instituicoesInteressadas;
	}
	
	

	
}
