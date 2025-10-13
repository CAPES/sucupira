package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;

/**
 * 
 * Entidade que representa a disciplina vinculada ao projeto minter dinter
 * @author Rafael Amorim
 *
 */

@Entity
@Table(schema="ppg_minter_dinter", name="disciplina_minter_dinter")
public class DisciplinaMinterDinter implements PersistDBLog, ICloneable<DisciplinaMinterDinter> {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_DISCIPLINA_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_disciplina_minter_dinter")
	private long id;
	
	/** Indica qual o projeto minter dinter vinculado à disciplina */
	@ManyToOne
	@JoinColumn(name="id_proposta_minter_dinter")
	private PropostaMinterDinter proposta;
	
	/** Indica qual a disciplina que se refere */
	@Column(name="id_disciplina")
	private long idDisciplina;
	
	@Column(name="NR_DISCIPLINA_MINTER_DINTER")
	private String numero;
	
	@Column(name="SG_DISCIPLINA_MINTER_DINTER")
	private String sigla;
	
	@Column(name="NM_DISCIPLINA_MINTER_DINTER")
	private String nome;
	
	@Lob
	@Column(name="TX_BIBLIOGRAFIA")
	private String bibliografia;
	
	@Lob
	@Column(name="TX_EMENTA")
	private String ementa;
	
	@Column(name="QT_CREDITO")
	private long creditos;
	
	/** Indica se a disciplina será ofertada na ies promotora ou receptora */
	@Column(name="in_local_promotora")
	private boolean localPromotora;
	
	/** Indica se a disciplina é obrigatória */
	@Column(name="in_obrigatoria")
	private boolean obrigatoria;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Indica se a dsiciplina está selecionada */
	@Transient
	private boolean selecionado;
	
	@Transient
	private List<DisciplinaAreaMinterDinter> disciplinaAreas;
	
	@Transient
	private List<DisciplinaMinterDinterCurso> disciplinaCurso;
	
	@Transient
	private List<DocenteDisciplinaMinterDinter> disciplinaDocente;
	
	public DisciplinaMinterDinter(long id) {
		setId(id);
	}

	public DisciplinaMinterDinter() {
		
	}
	
	public DisciplinaMinterDinter(Disciplina disciplina) {
		setIdDisciplina(disciplina.getId());
		setNome(disciplina.getNome());
		setNumero(disciplina.getNumero());
		setSigla(disciplina.getSigla());
		setCreditos(disciplina.getCreditos());
		setEmenta(disciplina.getEmenta());
		setBibliografia(disciplina.getBibliografia());
		setObrigatoria(disciplina.isObrigatoria());
	}	

	public DisciplinaMinterDinter(AddDisciplina disciplina) {
		setIdDisciplina(disciplina.getIdDisciplina());
		setNome(disciplina.getNomeDisciplina());
		setNumero(disciplina.getNumeroDisciplina());
		setSigla(disciplina.getSiglaDisciplina());
		setCreditos(disciplina.getQtdCreditos());
		setEmenta(disciplina.getEmenta());
		setBibliografia(disciplina.getBibliografia());
		setObrigatoria(disciplina.isObrigatoria());
	}
	
	public DisciplinaMinterDinter clone(){
		DisciplinaMinterDinter disciplina = CloneUtil.clone(this);
		
		disciplina.proposta = CloneUtil.clone(this.proposta);
		disciplina.disciplinaAreas = (List<DisciplinaAreaMinterDinter>) CloneUtil.cloneCloneable(disciplinaAreas);
		disciplina.disciplinaCurso = (List<DisciplinaMinterDinterCurso>) CloneUtil.cloneCloneable(disciplinaCurso);
		
		return disciplina;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaMinterDinter getProposta() {
		return proposta;
	}

	public void setProposta(PropostaMinterDinter proposta) {
		this.proposta = proposta;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getBibliografia() {
		return bibliografia;
	}

	public void setBibliografia(String bibliografia) {
		this.bibliografia = bibliografia;
	}

	public String getEmenta() {
		return ementa;
	}

	public void setEmenta(String ementa) {
		this.ementa = ementa;
	}

	public long getCreditos() {
		return creditos;
	}

	public void setCreditos(long creditos) {
		this.creditos = creditos;
	}

	public boolean isLocalPromotora() {
		return localPromotora;
	}

	public void setLocalPromotora(boolean localPromotora) {
		this.localPromotora = localPromotora;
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

	public boolean isObrigatoria() {
		return obrigatoria;
	}

	public void setObrigatoria(boolean obrigatoria) {
		this.obrigatoria = obrigatoria;
	}

	public long getIdDisciplina() {
		return idDisciplina;
	}

	public void setIdDisciplina(long idDisciplina) {
		this.idDisciplina = idDisciplina;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public List<DisciplinaMinterDinterCurso> getDisciplinaCurso() {
		return disciplinaCurso;
	}

	public void setDisciplinaCurso(List<DisciplinaMinterDinterCurso> disciplinaCurso) {
		this.disciplinaCurso = disciplinaCurso;
	}

	public List<DisciplinaAreaMinterDinter> getDisciplinaAreas() {
		return disciplinaAreas;
	}

	public void setDisciplinaAreas(List<DisciplinaAreaMinterDinter> disciplinaAreas) {
		this.disciplinaAreas = disciplinaAreas;
	}
	
	public String getDenominacao(){
		return nome + (isObrigatoria() ? " (Obrigatória)" : "");
	}
	
	public List<DocenteDisciplinaMinterDinter> getDisciplinaDocente() {
		return disciplinaDocente;
	}

	public void setDisciplinaDocente(
			List<DocenteDisciplinaMinterDinter> disciplinaDocente) {
		this.disciplinaDocente = disciplinaDocente;
	}

	@Override
	public boolean equals(Object obj) {

		if (obj == null)
			return false;
		
		if (obj instanceof DisciplinaMinterDinter)
			if (this.id != 0)
				return ((DisciplinaMinterDinter) obj).getId() == this.id;
		
		return false;
	}
}
