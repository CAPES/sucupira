package br.gov.capes.sucupira.lattes.dominio;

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
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * 
 * Classe que representa uma associação de uma produção do Lattes com uma produção do Sucupira
 * @author Rafael Amorim
 *
 */

@Entity
@Table(name="associacao_producao", schema="ppg_online")
public class AssociacaoProducao implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_ASSOCIACAO_PRODUCAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_associacao_producao")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_producao_intelectual")
	private Producao producao;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_historico_atual")
	private HistoricoAssociacaoProducao historicoAtual;

	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_producao")
	private TipoProducao tipoProducaoLattes;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_subtp_producao")
	private SubtipoProducao subTipoProducaoLattes;
	
	@Column(name="an_producao")
	private Integer ano;
	
	@Column(name="nm_producao")
	private String tituloProducaoLattes;
	
	@Column(name="dh_associacao")
	private Date dhCadastro;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@OneToMany(mappedBy = "associacao", fetch = FetchType.LAZY) 
	@OrderBy("dhUltimaAlteracao DESC")
	List<HistoricoAssociacaoProducao> historico;
	

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public HistoricoAssociacaoProducao getHistoricoAtual() {
		return historicoAtual;
	}

	public void setHistoricoAtual(HistoricoAssociacaoProducao historicoAtual) {
		this.historicoAtual = historicoAtual;
	}

	public TipoProducao getTipoProducaoLattes() {
		return tipoProducaoLattes;
	}

	public void setTipoProducaoLattes(TipoProducao tipoProducaoLattes) {
		this.tipoProducaoLattes = tipoProducaoLattes;
	}

	public SubtipoProducao getSubTipoProducaoLattes() {
		return subTipoProducaoLattes;
	}

	public void setSubTipoProducaoLattes(SubtipoProducao subTipoProducaoLattes) {
		this.subTipoProducaoLattes = subTipoProducaoLattes;
	}
	
	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public String getTituloProducaoLattes() {
		return tituloProducaoLattes;
	}

	public void setTituloProducaoLattes(String tituloProducaoLattes) {
		this.tituloProducaoLattes = tituloProducaoLattes;
	}

	public Date getDhCadastro() {
		return dhCadastro;
	}

	public void setDhCadastro(Date dhCadastro) {
		this.dhCadastro = dhCadastro;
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

	public List<HistoricoAssociacaoProducao> getHistorico() {
		return historico;
	}

	public void setHistorico(List<HistoricoAssociacaoProducao> historico) {
		this.historico = historico;
	}
	
	

}
