package br.gov.capes.sucupira.ppgcoleta.dominio;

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

import br.gov.capes.arq.dominio.PersistDBColeta;

@Entity
@Table(name="ADD_CATEGORIA_DOCENTE", schema="ppg_coleta")
public class AddCategoriaDocente implements PersistDBColeta {	
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_categoria_docente", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ADD_CATEGORIA_DOCENTE")
	private long id;
	
	/** Representa os principais dados de Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_DOCENTE")
	private AddDocente addDocente;
	
	/** Representa o identificador único da categoria */
	@Column(name="ID_CATEGORIA_DOCENTE")
	private long idCategoriaDocente;
	
	/** Representa o identificador único da categoria */
	@Column(name="ID_DOCENTE_CATEGORIA")
	private Long idDocenteCategoria;
	
	/** Representa a denominação da categoria */
	@Column(name="NM_CATEGORIA_DOCENTE")
	private String denominacao;	
	
	/** Indica a data de início nesta categoria */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO")
	private Date dataInicio;
	
	/** Indica a data de fim nesta categoria */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM")
	private Date dataFim;
	
	/**
	 * Armazena a data da categoria do docente
	 */
	@Column(name="QT_CARGA_HORARIA_SEM")
	private Integer cargaHorariaSemanal;
	
	/** Representa o usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa a data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;	

	public AddDocente getAddDocente() {
		return addDocente;
	}

	public void setAddDocente(AddDocente addDocente) {
		this.addDocente = addDocente;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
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

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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

	public Integer getCargaHorariaSemanal() {
		return cargaHorariaSemanal;
	}

	public void setCargaHorariaSemanal(Integer cargaHorariaSemanal) {
		this.cargaHorariaSemanal = cargaHorariaSemanal;
	}

	public long getIdCategoriaDocente() {
		return idCategoriaDocente;
	}

	public void setIdCategoriaDocente(long idCategoriaDocente) {
		this.idCategoriaDocente = idCategoriaDocente;
	}

	public Long getIdDocenteCategoria() {
		return idDocenteCategoria;
	}

	public void setIdDocenteCategoria(Long idDocenteCategoria) {
		this.idDocenteCategoria = idDocenteCategoria;
	}
	
}