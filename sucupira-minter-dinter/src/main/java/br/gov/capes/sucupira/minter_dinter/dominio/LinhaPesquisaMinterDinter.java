package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(schema="ppg_minter_dinter", name="linha_pesquisa_minter_dinter")
public class LinhaPesquisaMinterDinter implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_LINHA_PESQ_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_linha_pesquisa_mint_dint")
	private long id;
	
	/** Indica qual Linha de Pesquisa está referenciando */
	@Column(name="id_linha_pesquisa")
	private long idLinhaPesquisa;
	
	/** Indica qual projeto minter/dinter esta linha está vinculada */
	@ManyToOne
	@JoinColumn(name="id_proposta_minter_dinter")
	private PropostaMinterDinter projeto;
	
	/** Indica qual área de concentração minter/dinter esta linha está vinculada */
	@ManyToOne
	@JoinColumn(name="id_area_concent_minter_dinter")
	private AreaConcentracaoMinterDinter areaConcentracao;
	
	@Column(name="NM_LINHA_PESQ_MINTER_DINTER")
	private String nome;
	
	@Lob
	@Column(name="DS_LINHA_PESQ_MINTER_DINTER")
	private String descricao;
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO")
	private Date dataInicio;
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM")
	private Date dataFim;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	@Transient
	private boolean selecionada;
	
	public LinhaPesquisaMinterDinter() {
	
	}
	
	public LinhaPesquisaMinterDinter(AddContexto linhaPesquisa){
		setNome(linhaPesquisa.getNomeLinhaPesquisa());
		setDescricao(linhaPesquisa.getDescricaoLinhaPesquisa());
		setDataInicio(linhaPesquisa.getDataInicioLinha());
		setDataFim(linhaPesquisa.getDataFimLinha());
		setIdLinhaPesquisa(linhaPesquisa.getIdLinhaPesquisa());
		if (linhaPesquisa.getIdAreaConcentracao() != null)
			setAreaConcentracao(new AreaConcentracaoMinterDinter(linhaPesquisa));
	}
	
	public LinhaPesquisaMinterDinter(LinhaPesquisa linhaPesquisa) {
		setNome(linhaPesquisa.getNome());
		setDescricao(linhaPesquisa.getDescricao());
		setDataInicio(linhaPesquisa.getDhInicio());
		setDataFim(linhaPesquisa.getDhFim());
		setIdLinhaPesquisa(linhaPesquisa.getId());
		if (linhaPesquisa.getIdAreaConcentracaoPrograma() != null)
			setAreaConcentracao(new AreaConcentracaoMinterDinter(linhaPesquisa));
		
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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

	public long getIdLinhaPesquisa() {
		return idLinhaPesquisa;
	}

	public void setIdLinhaPesquisa(long linha) {
		this.idLinhaPesquisa = linha;
	}

	public PropostaMinterDinter getProjeto() {
		return projeto;
	}

	public void setProjeto(PropostaMinterDinter projeto) {
		this.projeto = projeto;
	}

	public AreaConcentracaoMinterDinter getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(AreaConcentracaoMinterDinter area) {
		this.areaConcentracao = area;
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

	public boolean isSelecionada() {
		return selecionada;
	}

	public void setSelecionada(boolean selecionada) {
		this.selecionada = selecionada;
	}
	
}
