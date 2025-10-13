package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;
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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Entidade que representa a Clientela Visita
 * 
 * @author Taeko Elias
 *
 */
@Entity
@Table(name="CLIENTELA_VISITA", schema = "PPG_AVALIACAO")
public class ClientelaVisita implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_CLIENTELA_VISITA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_CLIENTELA_VISITA")
	private long id;
	
	/** Representa a área de avaliação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_AREA_AVALIACAO")
	private AreaAvaliacao areaAvaliacao;
	
	/** Representa a sub diligência */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_SUB_DILIGENCIA")
	private SubDiligencia subDiligencia;
	
	/** Representa a Instituição de Ensino */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_INSTITUICAO_ENSINO")
	private InstituicaoEnsino instituicao;
	
	/** Identificador do evento da secretaria de assuntos estudantis */
	@Column(name="ID_EVENTO_SAE")
	private long idEventoSAE;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa os consultores de área */
	@Transient
	private List<RelacionamentoPessoa> consultores;
	
	@Transient
	private Map<Character,CoordenacaoArea> coordenadores;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializarDados(){
		areaAvaliacao = new AreaAvaliacao();
		subDiligencia = new SubDiligencia();
		subDiligencia.inicializarDados();
		instituicao = new InstituicaoEnsino();
		instituicao.inicializarVariaveis();
	}
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}

	public InstituicaoEnsino getInstituicao() {
		return instituicao;
	}

	public void setInstituicao(InstituicaoEnsino instituicao) {
		this.instituicao = instituicao;
	}

	public long getIdEventoSAE() {
		return idEventoSAE;
	}

	public void setIdEventoSAE(long idEventoSAE) {
		this.idEventoSAE = idEventoSAE;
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

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ClientelaVisita){
			if(this.getId() != 0)
				return ((ClientelaVisita)obj).getId() == this.getId();
		}
		return false;
	}

	public List<RelacionamentoPessoa> getConsultores() {
		return consultores;
	}

	public void setConsultores(List<RelacionamentoPessoa> consultores) {
		this.consultores = consultores;
	}
	
	public Map<Character, CoordenacaoArea> getCoordenadores() {
		return coordenadores;
	}
	
	public void setCoordenadores(Map<Character, CoordenacaoArea> coordenadores) {
		this.coordenadores = coordenadores;
	}
}
