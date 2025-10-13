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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

/**
 * Entidade que representa um afastamento docente
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="docente_afastamento", schema="ppg_online")
public class DocenteAfastamento implements PersistDBLog, ICloneable<DocenteAfastamento>{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_DOCENTE_AFASTAMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_DOCENTE_AFASTAMENTO")
	private long id;
	
	/** Motivo do afastamento associado */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_motivo_afastamento")
	private MotivoAfastamento motivoAfastamento;
	
	/** Associa o Docente afastado */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_docente")
	private Docente docente;
	
	/** Associa a instituição do afastamento caso o motivo seja estágio */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_INSTITUICAO_ENSINO")
	private InstituicaoEnsino iesAfastamento;
	
	/** Data de início do afastamento */
	@Column(name="DT_INICIO_AFASTAMENTO")
	private Date dataInicioAfastamento;
	
	/** Data de fim do afastamento */
	@Column(name="DT_FIM_AFASTAMENTO")
	private Date dataFimAfastamento;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	@Override
	public DocenteAfastamento clone(){
		DocenteAfastamento afastamento = CloneUtil.clone(this);
		afastamento.motivoAfastamento = CloneUtil.clone(this.motivoAfastamento);
		afastamento.iesAfastamento = CloneUtil.clone(this.iesAfastamento);
		return afastamento;
	}
	
	@Override
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public Date getDataInicioAfastamento() {
		return dataInicioAfastamento;
	}

	public void setDataInicioAfastamento(Date dataInicioAfastamento) {
		this.dataInicioAfastamento = dataInicioAfastamento;
	}

	public Date getDataFimAfastamento() {
		return dataFimAfastamento;
	}

	public void setDataFimAfastamento(Date dataFimAfastamento) {
		this.dataFimAfastamento = dataFimAfastamento;
	}

	public MotivoAfastamento getMotivoAfastamento() {
		return motivoAfastamento;
	}

	public void setMotivoAfastamento(MotivoAfastamento motivoAfastamento) {
		this.motivoAfastamento = motivoAfastamento;
	}

	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public InstituicaoEnsino getIesAfastamento() {
		return iesAfastamento;
	}

	public void setIesAfastamento(InstituicaoEnsino iesAfastamento) {
		this.iesAfastamento = iesAfastamento;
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
		
		if(obj instanceof DocenteAfastamento){
			if(this.getId() != 0)
				return ((DocenteAfastamento)obj).getId() == this.getId();
		}
		return false;
	}

}
