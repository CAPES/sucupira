package br.gov.capes.sucupira.minter_dinter.dominio;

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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(schema="ppg_minter_dinter", name="area_concent_minter_dinter")
public class AreaConcentracaoMinterDinter implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_AREA_CONCENT_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_area_concent_minter_dinter")
	private long id;
	
	/** Indica qual projeto minter dinter a area de concentração está vinculada */
	@ManyToOne
	@JoinColumn(name="id_proposta_minter_dinter")
	private PropostaMinterDinter proposta;
	
	/** Indica qual área de concentração esta referenciando */
	@Column(name="ID_AREA_CONCENTRACAO_PROGRAMA")
	private long idAreaConcentracao;
	
	/** Nome da área de concentração */
	@Column(name="nm_area_concentracao")
	private String nome;
	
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
	
	public AreaConcentracaoMinterDinter(long id) {
		setId(id);
	}

	public AreaConcentracaoMinterDinter() {
		
	}

	public AreaConcentracaoMinterDinter(AddContexto areaConcentracao){
		setNome(areaConcentracao.getNomeAreaConcentracao());
		setDataInicio(areaConcentracao.getDataInicioArea());
		setDataFim(areaConcentracao.getDataFimArea());
		setIdAreaConcentracao(areaConcentracao.getIdAreaConcentracao());
	}
	
	
	public AreaConcentracaoMinterDinter(AreaConcentracaoPrograma areaConcentracao){
		setNome(areaConcentracao.getNome());
		setDataInicio(areaConcentracao.getDataInclusao());
		setDataFim(areaConcentracao.getDataExclusao());
		setIdAreaConcentracao(areaConcentracao.getId());
	}
	
	
	
	

	public AreaConcentracaoMinterDinter(LinhaPesquisa linhaPesquisa) {
		setNome(linhaPesquisa.getNome());
		setDataInicio(linhaPesquisa.getDhInicio());
		setDataFim(linhaPesquisa.getDhFim());
		setIdAreaConcentracao(linhaPesquisa.getIdAreaConcentracaoPrograma());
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

	public long getIdAreaConcentracao() {
		return idAreaConcentracao;
	}

	public void setIdAreaConcentracao(long idAreaConcentracao) {
		this.idAreaConcentracao = idAreaConcentracao;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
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

	public boolean isSelecionada() {
		return selecionada;
	}

	public void setSelecionada(boolean selecionada) {
		this.selecionada = selecionada;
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

		if (obj == null)
			return false;
		
		if (obj instanceof AreaConcentracaoMinterDinter)
			if (this.id != 0)
				return ((AreaConcentracaoMinterDinter) obj).getId() == this.id;
		
		return false;
	}
}
