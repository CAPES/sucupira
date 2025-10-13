package br.gov.capes.sucupira.coletaonline.dominio;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;


/**
 * Entidade que representa o relacionamento entre um trabalho de conclusão relacionado com uma produção
 * 
 * @author Felipe Gama
 * */

@Entity
@Table(name="trab_conclusao_producao", schema="ppg_online")
public class TrabalhoConclusaoProducao implements PersistDBLog {

	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_TRAB_CONCLUSAO_PRODUCAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TRAB_CONCLUSAO_PRODUCAO")
	private long id;
	
	/** Indica uma producação está relacionada com um trbalho de conclusão*/
	@ManyToOne
	@JoinColumn(name="ID_PRODUCAO_INTELECTUAL")
	private Producao producao;
	
	
	/** Indica o trabalho de conclusão está relacionado com uma produção*/
	@ManyToOne
	@JoinColumn(name="ID_TRABALHO_CONCLUSAO")
	private TrabalhoConclusao trabalhoConclusao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	@Column(name = "IN_PRODUCAO_PPG_ACADEMICO")
	private boolean isProducaoProgramaAcademico;
	
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public TrabalhoConclusao getTrabalhoConclusao() {
		return trabalhoConclusao;
	}

	public void setTrabalhoConclusao(TrabalhoConclusao trabalhoConclusao) {
		this.trabalhoConclusao = trabalhoConclusao;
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
		
		if(obj instanceof TrabalhoConclusaoProducao){
			if(this.getId() != 0){
				return ((TrabalhoConclusaoProducao)obj).getId() == this.getId();
			
			}else if(this.getProducao() != null && ((TrabalhoConclusaoProducao)obj).getProducao() != null){
				return ((TrabalhoConclusaoProducao)obj).getProducao().getId() == this.getProducao().getId();
			}
		}
		return false;
	}

	public boolean isProducaoProgramaAcademico() {
		return isProducaoProgramaAcademico;
	}

	public void setProducaoProgramaAcademico(boolean isProducaoProgramaAcademico) {
		this.isProducaoProgramaAcademico = isProducaoProgramaAcademico;
	}
}
