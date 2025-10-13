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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;

/**
 * Entidade que relaciona o trabalho de conclusão e financiador
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="trabalho_conclusao_ag_fomento", schema="ppg_online")
public class TrabalhoConclusaoFinanciador implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_TRABALHO_CONCLUSAO_AG_FOMEN", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TRAB_CONCLUSAO_AG_FOMENTO")
	private long id;
	
	/** Representa o trabalho de conclusão de curso */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_trabalho_conclusao")
	private TrabalhoConclusao trabalhoConclusao;
	
	/** Representa o programa financiador */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_programa_financiador")
	private ProgramaFinanciador programaFinanciador;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa a quantidade de meses referentes ao trabahlo de conclusão */
	@Column(name="qt_mes")
	private long qtMeses;

	public TrabalhoConclusaoFinanciador(){
		
	}
	
	public void init() {
		setTrabalhoConclusao(new TrabalhoConclusao());
		setProgramaFinanciador(new ProgramaFinanciador());
		getProgramaFinanciador().setFinanciador(new Financiador());
		getProgramaFinanciador().getFinanciador().setPapelPessoa(new PapelPessoa());
		getProgramaFinanciador().getFinanciador().getPapelPessoa().setPessoa(new PessoaFisica());
		setQtMeses(0);
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TrabalhoConclusao getTrabalhoConclusao() {
		return trabalhoConclusao;
	}

	public void setTrabalhoConclusao(TrabalhoConclusao trabalhoConclusao) {
		this.trabalhoConclusao = trabalhoConclusao;
	}

	public ProgramaFinanciador getProgramaFinanciador() {
		return programaFinanciador;
	}

	public void setProgramaFinanciador(ProgramaFinanciador programaFinanciador) {
		this.programaFinanciador = programaFinanciador;
	}

	public long getQtMeses() {
		return qtMeses;
	}

	public void setQtMeses(long qtMeses) {
		this.qtMeses = qtMeses;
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
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TrabalhoConclusaoFinanciador){
			if(this.getId() != 0)
				return ((TrabalhoConclusaoFinanciador)obj).getId() == this.getId();
		}
		return false;
	}
}
