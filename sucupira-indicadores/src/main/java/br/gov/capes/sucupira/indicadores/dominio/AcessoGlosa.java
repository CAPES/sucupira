package br.gov.capes.sucupira.indicadores.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

@Entity
@Table(name="acesso_glosa", schema="ppg_painel_indicadores")
public class AcessoGlosa implements PersistDBLog{

	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_acesso_glosa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ACESSO_GLOSA")
	private long id;
	
	/** Identifica o evento e área de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_FASE_EVENTO_GLOSA_AREA")
	private FaseEventoGlosaArea faseEvento;
	
	/** Consultor com acesso à glosa */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_RELACIONAMENTO")
	private RelacionamentoPessoa consultor;
	
	/** Programa que o consultor possui acesso */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FaseEventoGlosaArea getFaseEvento() {
		return faseEvento;
	}

	public void setFaseEvento(FaseEventoGlosaArea faseEvento) {
		this.faseEvento = faseEvento;
	}
	
	public RelacionamentoPessoa getConsultor() {
		return consultor;
	}

	public void setConsultor(RelacionamentoPessoa consultor) {
		this.consultor = consultor;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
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
	
}
