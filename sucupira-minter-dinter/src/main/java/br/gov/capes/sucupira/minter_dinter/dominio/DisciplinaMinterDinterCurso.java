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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;

@SuppressWarnings("serial")
@Entity
@Table(name="DISCIPLINA_MINTER_DINTER_CURSO", schema="PPG_MINTER_DINTER")
public class DisciplinaMinterDinterCurso implements PersistDBLog, ICloneable<DisciplinaMinterDinterCurso> {

	@Id
	@Column(name="ID_DISCIPLINA_MINT_DINT_CURS")
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_DISCIPLINA_MINTER_DINT_CURS", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	private long id;
	
	@ManyToOne
	@JoinColumn(name="ID_DISCIPLINA_MINTER_DINTER")
	private DisciplinaMinterDinter disciplinaMinterDinter;
	
	@Column(name="ID_CURSO")
	private long idCurso;
	
	@Column(name="NM_CURSO")
	private String nomeCurso;
	
	@Column(name="CD_CURSO_PPG")
	private String codigoCurso;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private GrauAcademico grauAcademico;
	
	public DisciplinaMinterDinterCurso clone(){
		DisciplinaMinterDinterCurso disciplinaCurso = CloneUtil.clone(this);
		disciplinaCurso.disciplinaMinterDinter = CloneUtil.clone(this.disciplinaMinterDinter);
		disciplinaCurso.grauAcademico = CloneUtil.clone(this.grauAcademico);
		
		return disciplinaCurso;
	}
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public DisciplinaMinterDinter getDisciplinaMinterDinter() {
		return disciplinaMinterDinter;
	}

	public void setDisciplinaMinterDinter(
			DisciplinaMinterDinter disciplinaMinterDinter) {
		this.disciplinaMinterDinter = disciplinaMinterDinter;
	}

	public long getIdCurso() {
		return idCurso;
	}

	public void setIdCurso(long idCurso) {
		this.idCurso = idCurso;
	}

	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}

	public String getCodigoCurso() {
		return codigoCurso;
	}

	public void setCodigoCurso(String codigoCurso) {
		this.codigoCurso = codigoCurso;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof DisciplinaMinterDinterCurso)
			if (this.id != 0)
				return ((DisciplinaMinterDinterCurso) obj).getId() == this.id;
		
		return false;
	}
	
	public String getDescricaoCurso(){
		return nomeCurso + (ValidatorUtil.isEmpty(grauAcademico) ? "" : " - " + grauAcademico.getDenominacao());
	}
}
