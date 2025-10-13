package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Representa os coordenadores interessados em uma solicitação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="interessado_solicitacao", schema="ppg_gestao")
public class InteressadoSolicitacao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_interessado_solicitacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_interessado_solicitacao")
	private long id;
	
	@Transient
	private CoordenadorPrograma usuarioInteressado;
	
	/** Representa o relacionamento pessoa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_RELACIONAMENTO")
	private RelacionamentoPessoa relacionamento;
	
	/** Indica o programa de pós-graduação da Instituição de Ensino */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_PROGRAMA_INSTITUICAO_ENSINO")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	/** Representa a solicitação de um coordenador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao")
	private SolicitacaoCoordenador solicitacao;
	
	/** Representa a data solicitação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_solicitacao")
	private Date dataSolicitacao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que representa o email do coordenador */
	@Transient
	private String email;
	
	/**
	 * Construtor padrão
	 */
	public InteressadoSolicitacao(){
		usuarioInteressado = new CoordenadorPrograma();
		solicitacao = new SolicitacaoCoordenador();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public CoordenadorPrograma getUsuarioInteressado() {
		return null;
	}

	public void setUsuarioInteressado(CoordenadorPrograma usuarioInteressado) {
		this.usuarioInteressado = null;
	}
	
	public String getIes(){
		if(relacionamento!= null && relacionamento.getSuperPapel() != null && relacionamento.getSuperPapel().getPessoa() != null && ValidatorUtil.isNotEmpty(relacionamento.getSuperPapel().getPessoa().getNmPessoa())) {
			return relacionamento.getSuperPapel().getPessoa().getNmPessoa();
		}
		return "-";			
	}
	
	public String getPrograma(){		
		if(programaInstituicaoEnsino != null && programaInstituicaoEnsino.getPrograma() != null && ValidatorUtil.isNotEmpty(programaInstituicaoEnsino.getPrograma().getNome())) {
			return programaInstituicaoEnsino.getPrograma().getNome();
		} else {
			return "-";
		}
	}

	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
	}

	public Date getDataSolicitacao() {
		return dataSolicitacao;
	}

	public void setDataSolicitacao(Date dataSolicitacao) {
		this.dataSolicitacao = dataSolicitacao;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(
			ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}
	
	
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof InteressadoSolicitacao){
			if(this.getId() != 0)
				return ((InteressadoSolicitacao)obj).getId() == this.getId();
		}
		return false;
	}
	
	

}
