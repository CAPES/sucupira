package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Collection;
import java.util.Date;
import java.util.List;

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
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

/**
 * Entidade que representa o contexto de avaliação
 * 
 * @author Taeko Elias
 *
 */

@Entity
@Table(name="CONTEXTO_AVALIACAO", schema = "PPG_AVALIACAO")
public class ContextoAvaliacao implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_CONTEXTO_AVALIACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_CONTEXTO_AVALIACAO")
	private long id;
	
	/** Representa a etapa de avaliação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_ETAPA_AVALIACAO")
	private EtapaAvaliacao etapaAvaliacao;
	
	/** Representa a área de avaliação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_AREA_AVALIACAO")
	private AreaAvaliacao areaAvaliacao;
	
	/** Representa a modalidade da área de avaliação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_PROGRAMA_MODALIDADE")
	private ProgramaModalidade modalidade;
	
	/** Identificador dos eventos da secretaria de assuntos estudantis */
	@Column(name = "ID_EVENTO_SAE")
	private Long idEventoSAE;
	
	/** Data de início do contexto da avaliação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO_CONTEXTO")
	private Date dataInicial;
	
	/** Data de fim do contexto de avaliação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_FIM_CONTEXTO")
	private Date dataFinal;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	/** Representa o contexto de relacionamento  */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="contextoAvaliacao")
	private Collection<ContextoRelacionamento> listaContextoRelacionamento;
	
	/** Transient que representa os consultores de área de avaliação */
	@Transient
	private List<RelacionamentoPessoa> consultores;
	
	/** Transient que representa uma modalidade SAE */
	@Transient
	private ModalidadeSAE modalidadeSAE;
	
	/** Representa o período de avaliação da clientela*/
	@Transient
	private PeriodoAvaliacao periodoAvaliacao;
	
	/** Representa o evento do SAE associado a clientela*/
	@Transient
	private EventoSAE eventoSAE;
	
	@Transient
	private List<? extends EntidadeAvaliativa> entidades;
	
	public ContextoAvaliacao() {
		
	}
	
	public ContextoAvaliacao(long id) {
		this.id = id;
	}
	
	public void inicializarDados(){
		setEtapaAvaliacao(new EtapaAvaliacao());
		setAreaAvaliacao(new AreaAvaliacao());
		setModalidade(new ProgramaModalidade());
		setDataInicial(null);
		setDataFinal(null);
	}
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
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

	public EtapaAvaliacao getEtapaAvaliacao() {
		return etapaAvaliacao;
	}

	public void setEtapaAvaliacao(EtapaAvaliacao etapaAvaliacao) {
		this.etapaAvaliacao = etapaAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}
	
	public Long getIdEventoSAE() {
		return idEventoSAE;
	}

	public void setIdEventoSAE(Long idEventoSAE) {
		this.idEventoSAE = idEventoSAE;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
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
		
		if(obj instanceof ContextoAvaliacao){
			if(this.getId() != 0)
				return ((ContextoAvaliacao)obj).getId() == this.getId();
		}
		return false;
	}

	public Collection<ContextoRelacionamento> getListaContextoRelacionamento() {
		return listaContextoRelacionamento;
	}

	public void setListaContextoRelacionamento(
			Collection<ContextoRelacionamento> listaContextoRelacionamento) {
		this.listaContextoRelacionamento = listaContextoRelacionamento;
	}

	public List<RelacionamentoPessoa> getConsultores() {
		return consultores;
	}

	public void setConsultores(List<RelacionamentoPessoa> consultores) {
		this.consultores = consultores;
	}

	public ModalidadeSAE getModalidadeSAE() {
		return modalidadeSAE;
	}

	public void setModalidadeSAE(ModalidadeSAE modalidadeSAE) {
		this.modalidadeSAE = modalidadeSAE;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public EventoSAE getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(EventoSAE eventoSAE) {
		this.eventoSAE = eventoSAE;
	}

	public List<? extends EntidadeAvaliativa> getEntidades() {
		return entidades;
	}

	public void setEntidades(List<? extends EntidadeAvaliativa> entidades) {
		this.entidades = entidades;
	}
	
}
