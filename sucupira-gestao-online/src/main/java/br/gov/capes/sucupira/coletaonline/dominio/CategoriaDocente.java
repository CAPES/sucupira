package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa a categoria do docente
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="categoria_docente", schema="ppg_online")
public class CategoriaDocente implements PersistDBLog{
	
	public static final long PERMANENTE = 1;
	public static final long VISITANTE = 2;
	public static final long COLABORADOR = 3;

	/** Identificador da entidade */
	@Id
	@Column(name="id_categoria_docente")
	private long id;

	/** Representa a denominação da categoria */
	@Column(name="nm_categoria_docente")
	private String denominacao;
	
	/** Representa a decrição da categoria */
	@Column(name="ds_categoria_docente")
	private String descricao;
	
	/** Representa a data de início da categoria docente */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Representa a data de fim da categoria docente */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private int qtdCargaHorariaSemanal;

	/**
	 * Construtor padrão
	 */
	public CategoriaDocente() {
		
	}
	
	public CategoriaDocente(Long id) {
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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

	public boolean isPermanente(){
		return this.id == PERMANENTE ;
	}
	
	public boolean isVisitante(){
		return this.id == VISITANTE ;
	}

	public boolean isColaborador(){
		return this.id == COLABORADOR ;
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
		
		if(obj instanceof CategoriaDocente){
			if(this.getId() != 0){
				return ((CategoriaDocente)obj).getId() == this.getId();
			}
		}
		return false;
	}

	public int getQtdCargaHorariaSemanal() {
		return qtdCargaHorariaSemanal;
	}

	public void setQtdCargaHorariaSemanal(int qtdCargaHorariaSemanal) {
		this.qtdCargaHorariaSemanal = qtdCargaHorariaSemanal;
	}

	public boolean isEmpty() {
		// TODO Auto-generated method stub
		return false;
	}

}
