package br.gov.capes.sucupira.coletaonline.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Esta entidade é responsável por armazenar os dados principais dos programas de pós graduação
 *  
 * @author Igor Linnik 
 *
 */
@Entity
@Table(name="COORDENADOR_PROGRAMA_LOCAL",schema="PPG_ONLINE")
public class CoordenadorProgramaLocal implements PersistDBLog {	
	
	/** Chave Primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_COORDENADOR_PROGRAMA_LOCAL", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_COORDENADOR_PROGRAMA_LOCAL")
	private long id;	
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o relacionamento pessoa associado ao coordenador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN)
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamentoPessoa;
	
	/** Representa a data de início do programa */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio")
	private Date dataInicio;
	
	/** Representa a data de fim do programa */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim")
	private Date dataFim;
	
	/** Representa o programa de pós-graduação vinculado a instituição de ensino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN)
	@ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="ID_PROGRAMA_INSTITUICAO_ENSINO")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;

	@Override
	public long getId() {		
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;		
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

	public RelacionamentoPessoa getRelacionamentoPessoa() {
		return relacionamentoPessoa;
	}

	public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
		this.relacionamentoPessoa = relacionamentoPessoa;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(
			ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}
	
	public String getNome() {
		
		if(relacionamentoPessoa == null || relacionamentoPessoa.getSubPapel() == null || relacionamentoPessoa.getSubPapel().getPessoa() == null || ValidatorUtil.isEmpty(relacionamentoPessoa.getSubPapel().getPessoa().getNmPessoa())) {
			return " - ";
		}
		
		return relacionamentoPessoa.getSubPapel().getPessoa().getNmPessoa();
	}
	
	public String getNomeInstituicaoEnsino() {
		
		if(programaInstituicaoEnsino == null || programaInstituicaoEnsino.getInstituicaoEnsino() == null || ValidatorUtil.isEmpty(programaInstituicaoEnsino.getInstituicaoEnsino().getNomeSigla())) {
			return " - ";			
		}		
		
		return programaInstituicaoEnsino.getInstituicaoEnsino().getNomeSigla();
		
	}
	

}