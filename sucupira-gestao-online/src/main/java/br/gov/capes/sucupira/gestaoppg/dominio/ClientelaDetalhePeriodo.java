package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

/**
 * Representa o detalhamento de uma clientela em um determinado calendário
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="clientela_detalhe_periodo", schema="ppg_gestao")
public class ClientelaDetalhePeriodo implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_clientela_detalhe_periodo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_clientela_detalhe_periodo")
	private long id;
	
	/** Indica a denominação da clientela */
	@Column(name="nm_clientela")
	private String denominacao;
	
	/** Indica o calendário associado à clientela */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_calendario_evento")
	private CalendarioColetaDados calendario;
	
	/** Indica a data de ínicio do período */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dataInicio;
	
	/** Indica a data de fim do período */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dataFim;
	
	/** Representa a data de fim de homologação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim_homologacao")
	private Date dataFinalHomologacao;
	
	/** Indica a observação da clientela */
	@Column(name="ds_observacao")
	private String observacao;
	
	/** Data de exclusão da clientela */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_exclusao")
	private Date dataExclusao;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Indica a associação da clientela e os programas */
	@OneToMany(mappedBy = "clientela", fetch= FetchType.LAZY)
	private Collection<ClientelaPrograma> clientelaPrograma;
	
	/** Indica os programas adicionados à clientela */
	@Transient
	private Map<InstituicaoEnsino, Collection<Programa>> mapaProgramaIes;
	
	/** Transient que representa a quantidade de programas da clientela */
	@Transient
	private long qtdProgramas;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		calendario = new CalendarioColetaDados();
		clientelaPrograma = new ArrayList<ClientelaPrograma>();
		mapaProgramaIes = new HashMap<InstituicaoEnsino, Collection<Programa>>();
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

	public CalendarioColetaDados getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioColetaDados calendario) {
		this.calendario = calendario;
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
	
	public String getDescricaoPeriodo(){
		return CalendarUtil.format(dataInicio, "dd/MM/yyyy") + " à " + CalendarUtil.format(dataFim, "dd/MM/yyyy");
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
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

	public Collection<ClientelaPrograma> getClientelaPrograma() {
		return clientelaPrograma;
	}

	public void setClientelaPrograma(Collection<ClientelaPrograma> clientelaPrograma) {
		this.clientelaPrograma = clientelaPrograma;
	}
	
	public boolean containsPrograma(Programa programa){
		for(ClientelaPrograma cp : clientelaPrograma)
			if(cp.getPrograma().equals(programa))
				return true;
		return false;
	}
	
	public long getQuantidadeProgramas(){
		if(!ValidatorUtil.isEmpty(clientelaPrograma))
			return clientelaPrograma.size();
		else
			return qtdProgramas;
	}
	
	public List<Programa> getProgramasAssociados() {
		List<Programa> programas = new ArrayList<Programa>();
		
		if(ValidatorUtil.isEmpty(clientelaPrograma))
			return null;
		
		for(ClientelaPrograma cp : clientelaPrograma)
			programas.add(cp.getPrograma());
		
		return programas;
	}
	
	public ClientelaPrograma getClientelaPrograma(Programa programa){
		for(ClientelaPrograma cp : clientelaPrograma){
			if(cp.getPrograma().equals(programa))
				return cp;
		}
		return null;
	}

	public Map<InstituicaoEnsino, Collection<Programa>> getMapaProgramaIes(){
		return mapaProgramaIes;
	}

	public void setMapaProgramaIes(Map<InstituicaoEnsino, Collection<Programa>> mapaProgramaIes){
		this.mapaProgramaIes = mapaProgramaIes;
	}
	
	public List<InstituicaoEnsino> getListaInstituicoesMapa(){
		return CollectionUtil.toList(mapaProgramaIes.keySet());
	}
	
	public List<Programa> getListaProgramasMapa(InstituicaoEnsino ies){
		if(ies == null || !mapaProgramaIes.containsKey(ies)){
			return new ArrayList<>();
		}
		return CollectionUtil.toList(mapaProgramaIes.get(ies));
	}
	
	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}

	public long getQtdProgramas() {
		return qtdProgramas;
	}

	public void setQtdProgramas(long qtdProgramas) {
		this.qtdProgramas = qtdProgramas;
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
		
		if(obj instanceof ClientelaDetalhePeriodo){
			return ((ClientelaDetalhePeriodo)obj).getId() == this.getId();
		}
		return false;
	}

	public Date getDataFinalHomologacao() {
		return dataFinalHomologacao;
	}

	public void setDataFinalHomologacao(Date dataFinalHomologacao) {
		this.dataFinalHomologacao = dataFinalHomologacao;
	}

}
