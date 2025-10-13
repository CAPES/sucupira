package br.gov.capes.sucupira.minter_dinter.dominio;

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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * 
 * Entidade que representa o relacionamento entre uma disciplina e uma área de concentração no projeto minter dinter
 * @author Rafael Amorim
 *
 */
@Entity
@Table(schema="ppg_minter_dinter", name="disciplina_area_minter_dinter")
public class DisciplinaAreaMinterDinter implements PersistDBLog, ICloneable<DisciplinaAreaMinterDinter> {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_DISC_AREA_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_disciplina_area_concent_md")
	private long id;
	
	/** Disciplina que está vinculada à área de concentração */
	@ManyToOne
	@JoinColumn(name="id_disciplina_minter_dinter")
	private DisciplinaMinterDinter disciplina;
	
	/** Área de concentração que está vinculada à disciplina */
	@ManyToOne
	@JoinColumn(name="id_area_concent_minter_dinter")
	private AreaConcentracaoMinterDinter areaConcentracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	public void inicializarDados(){
		this.disciplina = new DisciplinaMinterDinter();
		this.areaConcentracao = new AreaConcentracaoMinterDinter();
	}
	
	public DisciplinaAreaMinterDinter clone(){
		DisciplinaAreaMinterDinter disciplinaArea = CloneUtil.clone(this);
		disciplinaArea.areaConcentracao = CloneUtil.clone(this.areaConcentracao);
		disciplinaArea.disciplina = CloneUtil.clone(this.disciplina);
		
		return disciplinaArea;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public DisciplinaMinterDinter getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(DisciplinaMinterDinter disciplina) {
		this.disciplina = disciplina;
	}

	public AreaConcentracaoMinterDinter getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(AreaConcentracaoMinterDinter areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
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
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof DisciplinaAreaMinterDinter)
			if (this.id != 0)
				return ((DisciplinaAreaMinterDinter) obj).getId() == this.id;
			
		return false;
	}

}
