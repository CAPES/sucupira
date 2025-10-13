package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(schema="PPG_AVALIACAO", name="RECURSO_INSTANCIA_SUPERIOR")
public class RecursoInstanciaSuperior implements PersistDBLog,EntidadeComArquivo<RecursoInstanciaDoc> {

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_RECURSO_INSTANCIA_SUPERIOR", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_RECURSO_INSTANCIA_SUPERIOR",nullable=false)
	private long id;

	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_FICHA_AVALIACAO")
	private FichaAvaliacaoPrograma fichaAvaliacao;
	
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="ID_TP_AVALIACAO",nullable=false)
	private TipoAvaliacao tipoAvaliacao;
	
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="ID_PERIODO_AVALIACAO",nullable=false)
	private PeriodoAvaliacao periodoAvaliacao;
	
	@Enumerated(EnumType.STRING)
	@Column(name="ST_RECURSO")
	private StatusRecursoInstanciaSuperior statusRecurso;
	
	@Column(name="DT_RECURSO")
	@Temporal(TemporalType.DATE)
	private Date dataRecurso;
	
	@Column(name="DT_PUBLICACAO")
	@Temporal(TemporalType.DATE)
	private Date dataPublicacao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@Lob
	@Column(name="TX_JUSTIFICATIVA", columnDefinition="clob", length=40000)
	private String justificativa;
	
	@Lob
	@Column(name="TX_JUSTIFICATIVA_PRO_REITOR", columnDefinition="clob", length=40000)
	private String justificativaProreitor;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy="recurso")
	private List<RecursoInstanciaDoc> documentos;
	
	@Transient
	private Arquivo arquivo;
		
	
	
	public RecursoInstanciaSuperior() {
		// Auto-generated constructor
				
	}

	public void inicializaDados(){
		tipoAvaliacao = new TipoAvaliacao();
		periodoAvaliacao = new PeriodoAvaliacao();
		documentos = new ArrayList<RecursoInstanciaDoc>();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	@Override
	public List<RecursoInstanciaDoc> getArquivosRemovidos() {

		return null;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RecursoInstanciaSuperior other = (RecursoInstanciaSuperior) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	@Override
	public String getDescritorArquivo() {
		return null;
	}

	@Override
	public List<RecursoInstanciaDoc> getArquivos() {
		return null;
	}

	public FichaAvaliacaoPrograma getFichaAvaliacao() {
		return fichaAvaliacao;
	}

	public void setFichaAvaliacao(FichaAvaliacaoPrograma fichaAvaliacao) {
		this.fichaAvaliacao = fichaAvaliacao;
	}

	public Date getDataRecurso() {
		return dataRecurso;
	}

	public void setDataRecurso(Date dataRecurso) {
		this.dataRecurso = dataRecurso;
	}

	public Date getDataPublicacao() {
		return dataPublicacao;
	}

	public void setDataPublicacao(Date dataPublicacao) {
		this.dataPublicacao = dataPublicacao;
	}

	public String getJustificativaProreitor() {
		return justificativaProreitor;
	}

	public void setJustificativaProreitor(String justificativaProreitor) {
		this.justificativaProreitor = justificativaProreitor;
	}

	public StatusRecursoInstanciaSuperior getStatusRecurso() {
		return statusRecurso;
	}

	public void setStatusRecurso(StatusRecursoInstanciaSuperior statusRecurso) {
		this.statusRecurso = statusRecurso;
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

	public List<RecursoInstanciaDoc> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<RecursoInstanciaDoc> documentos) {
		this.documentos = documentos;
	}

	public RecursoInstanciaDoc getDocumento() {
		if(documentos!=null && documentos.size()>0) {
			return documentos.get(0);
		}
		return null;
	}
	
}
