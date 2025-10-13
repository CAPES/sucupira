package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaJuridica;

@Entity
@Table(name="CONSULTOR_AGENDA_DESTAQUE",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class ConsultorAgendaDestaque implements PersistDBLog{	
	/**
	 * 
	 */
	private static final long serialVersionUID = 5922665150994917654L;

	@Id
	@SequenceGenerator(name="seqConsultorAgendaDestaque", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_CONSULTOR_AGENDA_DESTAQUE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqConsultorAgendaDestaque")
	@Column(name="ID_CONSULTOR_AGENDA_DESTAQUE", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_AGENDA_AVALIACAO_DESTAQUE")
	private AgendaAvaliacaoDestaque agendaDestaque;
	
	/** Representa a Instituição de Ensino ou Pessoa Jurídica */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_PESSOA_INSTITUICAO")
	private Pessoa pessoa;
	
	/** Representa a área de avaliação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_AREA_AVALIACAO")
	private AreaAvaliacao areaAvaliacao;
	
	@Column(name="ID_PESSOA_SAE", nullable=false)
	private long idPessoaSae;

	@Column(name="ID_COMISSAO_SAE", nullable=false)
	private long idComissaoSae;
	
	@Column(name="ID_EVENTO_ASSOCIADO_SAE", nullable=false)
	private long idEventoAssociadoSae;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;

		
	
	public ConsultorAgendaDestaque() {
		super();
		
		pessoa = new PessoaJuridica();
		areaAvaliacao = new AreaAvaliacao();
		
	}

	public ConsultorAgendaDestaque(long id) {
		super();
		this.id = id;

		pessoa = new PessoaJuridica();
		areaAvaliacao = new AreaAvaliacao();

		
	}
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}


	public long getIdPessoaSae() {
		return idPessoaSae;
	}

	public void setIdPessoaSae(long idPessoaSae) {
		this.idPessoaSae = idPessoaSae;
	}

	public long getIdComissaoSae() {
		return idComissaoSae;
	}

	public void setIdComissaoSae(long idComissaoSae) {
		this.idComissaoSae = idComissaoSae;
	}

	public long getIdEventoAssociadoSae() {
		return idEventoAssociadoSae;
	}

	public void setIdEventoAssociadoSae(long idEventoAssociadoSae) {
		this.idEventoAssociadoSae = idEventoAssociadoSae;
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

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public AgendaAvaliacaoDestaque getAgendaDestaque() {
		return agendaDestaque;
	}

	public void setAgendaDestaque(AgendaAvaliacaoDestaque agendaDestaque) {
		this.agendaDestaque = agendaDestaque;
	}

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}	
	
}

