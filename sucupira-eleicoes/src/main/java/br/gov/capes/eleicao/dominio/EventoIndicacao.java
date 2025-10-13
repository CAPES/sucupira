package br.gov.capes.eleicao.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;

/**
 * 
 * 
 * @author Sucupira-01
 *
 */
@Entity
@Table(name="evento_indicacao", schema="ppg_eleicao")
public class EventoIndicacao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_eleicao.sq_evento_indicacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_evento_indicacao")
	private long id;
	
	@Column(name="nm_evento_indicacao")
	private String nome;
	
	@Column(name="ds_evento_indicacao")
	private String descricao;
	
	@Column(name="dt_inicio_evento_indicacao")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dataInicio;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_fim_evento_indicacao")
	private Date dataFim;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Transient
	private List<GrupoElegivel> gruposElegiveis;
	
	@Transient
	private List<GrupoEleitor>  gruposEleitor;
	
	@Transient
	private List<Elegivel> elegiveis;
	
	@Transient
	private List<Eleitor> eleitores;
	

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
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

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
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

	public List<GrupoElegivel> getGruposElegiveis() {
		return gruposElegiveis;
	}

	public void setGruposElegiveis(List<GrupoElegivel> gruposElegiveis) {
		this.gruposElegiveis = gruposElegiveis;
	}

	public List<GrupoEleitor> getGruposEleitor() {
		return gruposEleitor;
	}

	public void setGruposEleitor(List<GrupoEleitor> gruposEleitor) {
		this.gruposEleitor = gruposEleitor;
	}
	
	public List<Elegivel> getElegiveis() {
		return elegiveis;
	}

	public void setElegiveis(List<Elegivel> elegiveis) {
		this.elegiveis = elegiveis;
	}

	public List<Eleitor> getEleitores() {
		return eleitores;
	}

	public void setEleitores(List<Eleitor> eleitores) {
		this.eleitores = eleitores;
	}

	public String getPeriodo(){
		return CalendarUtil.format(getDataInicio(), "dd/MM/yyyy") + " a " + CalendarUtil.format(getDataFim(), "dd/MM/yyyy");
	}
	
	public boolean isVigente(){
		return !dataFim.before(CalendarUtil.descartarHoras(new Date())) && !dataInicio.after(CalendarUtil.descartarHoras(new Date()));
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
		
		if(obj instanceof EventoIndicacao){
			if(this.getId() != 0)
				return ((EventoIndicacao)obj).getId() == this.getId();
		}
		return false;
	}
	
}