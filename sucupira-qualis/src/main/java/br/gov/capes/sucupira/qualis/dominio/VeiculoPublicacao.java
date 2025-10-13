package br.gov.capes.sucupira.qualis.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_online.adapter.dominio.SubtipoProducaoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.ClassificacaoVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;

/**
 * Representa um conjunto de produções intelectuais.
 * 
 * Ex.: Períodicos, Anais, Jornais e Revistas. (O Livro não é veículo)
 * 
 * Representa os dados quanto aos títulos dos veículos padronizados e a 
 * representação quanto ao título que determinado veículo deverá referenciar quando for o caso.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="veiculo_publicacao", schema="ppg_qualis")
public class VeiculoPublicacao implements VeiculoPublicacaoAdapter, Comparable<VeiculoPublicacaoAdapter>{
	
	private static final int NUMERO_CARACTERES_QUEBRAR_LINHA = 60;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_veiculo_publicacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_veiculo_publicacao")
	private long id;
	
	/** Indica qual o tipo de produção do veículo de publicação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_subtp_producao")
	private SubtipoProducao subtipoProducao;
	
	/** Indica o título atribuído a determinado veículo apos sua padronização. */
	@Column(name="ds_titulo_padronizado")
	private String titulo;
	
	@Column(name="ds_titulo_padronizado_ascii")
	private String tituloAscii;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_identificador_veiculo")
	private IdentificadorVeiculo identificador;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_identificador_veiculo_l")
	private IdentificadorVeiculo identificadorL;
	
	@Column(name="tx_justificativa")
	private String justificativa;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Column(name="IN_ATIVO")
	private boolean ativo;
	
	@Transient
	private boolean principal;
	
	/** Indica a classificação mais atual do veículo. */
	@Transient
	private ClassificacaoVeiculo classificacao;
	
	@Transient
	private SugestaoClassificacaoVeiculo sugestao;
	
	@Transient
	private Map<String, String> mapaBasesValor;
	
	@Transient
	private boolean selecionado;
	
	@Transient
	private ClassificacaoVeiculo ultimaClassificacao;
	
	@Transient
	private int qtdProducoes;
	
	@Transient
	private AreaAvaliacao area;
	
	@Transient
	private Long idVeiculoUnificado;
	
	@Transient
	private List<VeiculoPublicacao> veiculosUnificados;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		subtipoProducao = new SubtipoProducao();
		classificacao = new ClassificacaoVeiculo();
		identificador = new IdentificadorVeiculo();
		identificadorL = new IdentificadorVeiculo();
		ultimaClassificacao = new ClassificacaoVeiculo();
		veiculosUnificados = new ArrayList<VeiculoPublicacao>();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SubtipoProducaoAdapter getSubtipoProducao() {
		return (SubtipoProducaoAdapter) subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducaoAdapter subtipoProducao) {
		this.subtipoProducao = (SubtipoProducao) subtipoProducao;
	}

	public ClassificacaoVeiculo getClassificacao() {
		return classificacao;
	}

	public void setClassificacao(ClassificacaoVeiculoAdapter classificacao) {
		this.classificacao = (ClassificacaoVeiculo) classificacao;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getTituloAscii() {
		return tituloAscii;
	}

	public void setTituloAscii(String tituloAscii) {
		this.tituloAscii = tituloAscii;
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
	
	public IdentificadorVeiculoAdapter getIdentificador() {
		return identificador;
	}

	public void setIdentificador(IdentificadorVeiculoAdapter identificador) {
		this.identificador = (IdentificadorVeiculo)identificador;
	}
	
	public IdentificadorVeiculo getIdentificadorL() {
		return identificadorL;
	}

	public void setIdentificadorL(IdentificadorVeiculo identificadorL) {
		this.identificadorL = identificadorL;
	}

	public String getIdentificadorTitulo(){
		String identificadorTitulo = new String();
		
		if(identificador != null && ValidatorUtil.isNotEmpty(identificador.getCodigo()))
			identificadorTitulo += "(" + identificador.getCodigo() + ") ";
		
		identificadorTitulo += titulo;
		
		return identificadorTitulo;
	}

	public SugestaoClassificacaoVeiculo getSugestao() {
		return sugestao;
	}

	public void setSugestao(SugestaoClassificacaoVeiculo sugestao) {
		this.sugestao = sugestao;
	}

	public Map<String, String> getMapaBasesValor() {
		return mapaBasesValor;
	}

	public void setMapaBasesValor(Map<String, String> mapaBasesValor) {
		this.mapaBasesValor = mapaBasesValor;
	}
	
	public ClassificacaoVeiculo getUltimaClassificacao() {
		return ultimaClassificacao;
	}

	public void setUltimaClassificacao(ClassificacaoVeiculo ultimaClassificacao) {
		this.ultimaClassificacao = ultimaClassificacao;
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
		
		if(obj instanceof VeiculoPublicacao){
			if(this.getId() != 0)
				return ((VeiculoPublicacao)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public int compareTo(VeiculoPublicacaoAdapter o) {
		return titulo.compareToIgnoreCase(o.getTitulo());
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public boolean isPrincipal() {
		return principal;
	}

	public void setPrincipal(boolean principal) {
		this.principal = principal;
	}

	public int getQtdProducoes() {
		return qtdProducoes;
	}

	public void setQtdProducoes(int qtdProducoes) {
		this.qtdProducoes = qtdProducoes;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public Long getIdVeiculoUnificado() {
		return idVeiculoUnificado;
	}

	public void setIdVeiculoUnificado(Long idVeiculoUnificado) {
		this.idVeiculoUnificado = idVeiculoUnificado;
	}

	public boolean isUnificado() {
		return ValidatorUtil.isNotEmpty(veiculosUnificados);
	}
	
	public String getDescricaoVeiculosUnificados(){
		String descricao = "";
		
		if(isUnificado()){
			for(VeiculoPublicacao v : veiculosUnificados){
				descricao += v.getTitulo() + "<br/>";
			}
		}
		
		return descricao;
	}
	
	public String getDescricaoIdentificadoresVeiculosUnificados(){
		String descricao = "";
		
		if(isUnificado()){
			for(VeiculoPublicacao v : veiculosUnificados){
				
				descricao += v.getIdentificador().getCodigo() != null ? v.getIdentificador().getCodigo() + " " : " <br/> ";
				
				if (v.getTitulo().length() > NUMERO_CARACTERES_QUEBRAR_LINHA){
					int linhasTitulos = (v.getTitulo().length() / NUMERO_CARACTERES_QUEBRAR_LINHA);
					for (int i = 0; i < linhasTitulos; i++){
						descricao += " <br/><br/> ";
					}
				} 
				
			}			
		}
		
		return descricao;
	}
	
	public String getDescricaoIdentificadorListagem(){
		String descricao = getIdentificador().getCodigo();
		
		if(ValidatorUtil.isEmpty(descricao))
			descricao = new String();
			
		if (titulo.length() > NUMERO_CARACTERES_QUEBRAR_LINHA){
			int linhasTitulos = (titulo.length() / NUMERO_CARACTERES_QUEBRAR_LINHA);
			for (int i = 0; i < linhasTitulos; i++){
				descricao += " <br/> ";
			}
		}
		
		return descricao;
	}

	public List<VeiculoPublicacao> getVeiculosUnificados() {
		return veiculosUnificados;
	}

	public void setVeiculosUnificados(List<VeiculoPublicacao> veiculosUnificados) {
		this.veiculosUnificados = veiculosUnificados;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}
	
}