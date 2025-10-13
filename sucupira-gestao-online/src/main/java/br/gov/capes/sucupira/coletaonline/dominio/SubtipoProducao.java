package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Comparator;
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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.comum.ppg_online.adapter.dominio.SubtipoProducaoAdapter;
import br.gov.capes.comum.ppg_online.adapter.dominio.TipoProducaoAdapter;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Entidade que representa um Subtipo de Produção Intelectual
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="TP_SUBTP_PRODUCAO", schema="ppg_online")
public class SubtipoProducao implements SubtipoProducaoAdapter, ICloneable<SubtipoProducao>, Comparator<SubtipoProducao>{
	
	public static final long TESE = 1;
	public static final long DISSERTACAO = 2;
	public static final long DESENVOLVIMENTO_MATERIAL_DIDATICO_INSTRUCIONAL = 3;
	public static final long DESENVOLVIMENTO_APLICATIVO = 4;
	public static final long EDITORIA = 5;
	public static final long DESENVOLVIMENTO_DE_PRODUTO = 6;
	public static final long APRESENTACAO_TRABALHO = 7;
	public static final long TRABALHO_EM_ANAIS = 8;
	public static final long ARTIGO_JORNAL_REVISTA = 9;
	public static final long OUTRO_BIBLIO = 10;
	public static final long SERVICOS_TECNICOS = 11;
	public static final long OUTRO_TEC = 12;
	public static final long CURSO_TEC_CURTA_DURACAO = 13;
	public static final long ORGANIZACAO_EVENTO = 14;
	public static final long PROGRAMA_RADIO_TV = 15;
	public static final long OUTRA_PRODUCAO_CULTURAL = 16;
	public static final long RELATORIO_PESQUISA = 17;
	public static final long ARTES_CENICAS = 18;
	public static final long ARTES_VISUAIS = 19;
	public static final long DESENVOLVIMENTO_TECNICA = 20;
	public static final long TRADUCAO = 21;
	public static final long MUSICA = 22;
	public static final long MANUTENCAO_OBRA_ARTISTICA = 23;
	public static final long MAQUETE = 24;
	public static final long ARTIGO_EM_PERIODICO = 25;
	public static final long LIVRO = 26;
	public static final long CARTAS_MAPAS_SIMILARES = 27;
	public static final long PARTITURA_MUSICAL = 28;
	public static final long PATENTE = 29;
	
	/** SubTipos Utilizados nos programas de modalidade profissional*/
	public static final long REVISÃO_SISTEMÁTICA_E_APROFUNDADA_DA_LITERATURA = 30;
	public static final long ARTIGO = 33;
	public static final long REGISTRO_DE_PROPRIEDADE_INTELECTUAL = 34;
	public static final long PROJETO_TÉCNICO = 35;
	public static final long PUBLICAÇÃO_TECNOLÓGICA = 36;
	public static final long DESENVOLVIMENTO_DE_APLICATIVO = 37;
	public static final long MATERIAL_DIDÁTICO_E_INSTRUCIONAL = 38;
	public static final long PRODUTO_PROCESSO_OU_TÉCNICA = 39;
	public static final long PRODUÇÃO_DE_PROGRAMAS_DE_MÍDIA = 40;
	public static final long EDITORIA_PROFFISIONAL = 41;
	public static final long COMPOSIÇÃO = 42;
	public static final long CONCERTO = 43;
	public static final long RELATÓRIO_FINAL_DE_PESQUISA = 44;
	public static final long SOFTWARE = 45;
	public static final long ESTUDO_DE_CASO = 46;
	public static final long RELATÓRIO_TÉCNICO_COM_REGRAS_DE_SIGILO = 47;
	public static final long MANUAL_DE_OPERAÇÃO_TÉCNICA = 48;
	public static final long PROTOCOLO_EXPERIMENTAL_OU_DE_APLICAÇÃO_EM_SERVIÇOS = 49;
	public static final long PROJETO_DE_APLICAÇÃO_OU_ADEQUAÇÃO_TECNOLÓGICA = 50;
	public static final long PROTÓTIPO_PARA_DESENVOLVIMENTO_OU_PRODUÇÃO_DE_INSTRUMENTOS = 51;
	public static final long EQUIPAMENTO_OU_KIT = 52;
	public static final long PROJETO_DE_INOVAÇÃO_TECNOLÓGICA = 53;
	public static final long PRODUÇÃO_ARTÍSTICA = 54;
	public static final long PROPOSTA_DE_INTERVENÇÃO_EM_PROCEDIMENTOS_CLÍNICOS_OU_DE_SERVIÇO_PERTINENTE = 55;
	public static final long OUTROS = 56;
	public static final long PATENTE_PROFISSIONAL = 57;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_TP_SUBTP_PRODUCAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TP_SUBTP_PRODUCAO")
	private long id;
	
	/** Indica a denominação do sub tipo de produção */
	@Column(name="NM_TP_SUBTP_PRODUCAO")
	private String nome;
	
	/** Representa a descrição do sub tipo de produção */
	@Column(name="DS_TP_SUBTP_PRODUCAO")
	private String descricao;
	
	/** Representa o tipo de produção */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_TP_PRODUCAO")
	private TipoProducao tipo;
	
	/** Representa o tipo de produção */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_producao_qualis", referencedColumnName="id_tipo_producao")
	private TipoProducaoQualis tipoProducaoQualis;
	
	/** Representa o campo de descrição Lattes */
	@Column(name="TX_CAMPO_LATTES")
	private String campoLattes;
	
	/** Indica se a produção está ativa */
	@Column(name="IN_ATIVO")
	private boolean inAtivo;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public SubtipoProducao(){
		tipo = new TipoProducao();
	}
	
	public SubtipoProducao(long id){
		this.id = id;
	}
	
	@Override
	public SubtipoProducao clone(){
		SubtipoProducao subtipo = CloneUtil.clone(this);
		subtipo.tipo = CloneUtil.cloneCloneable(this.tipo);
		subtipo.tipoProducaoQualis = CloneUtil.cloneCloneable(this.tipoProducaoQualis);
		return subtipo;
	}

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

	public TipoProducaoAdapter getTipo() {
		return tipo;
	}

	public void setTipo(TipoProducaoAdapter tipo) {
		this.tipo = (TipoProducao) tipo;
	}

	/**
	 * Retorna a situação da produção
	 * 
	 * @return
	 */
	public String getSituacao(){
		if(inAtivo)
			return "ATIVO";
		else
			return "INATIVO";
	}
	
	public boolean isAtivo(){
		return inAtivo;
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

	public TipoProducaoQualis getTipoProducaoQualis() {
		return tipoProducaoQualis;
	}

	public void setTipoProducaoQualis(TipoProducaoQualis tipoProducaoQualis) {
		this.tipoProducaoQualis = tipoProducaoQualis;
	}
	
	public String getCampoLattes() {
		return campoLattes;
	}

	public void setCampoLattes(String campoLattes) {
		this.campoLattes = campoLattes;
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
		
		if(obj instanceof SubtipoProducao){
			if(this.getId() != 0)
				return ((SubtipoProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public void setInAtivo(boolean inAtivo) {
		this.inAtivo = inAtivo;
	}
	
	public boolean isTese(){
		return id == TESE;
	}
	
	public boolean isDissertacao(){
		return id == DISSERTACAO;
	}
	
	public boolean isTeseOuDissertacao(){
		return isTese() || isDissertacao();
	}
	
	public boolean isArtigoEmPeriodico(){
		return id == ARTIGO_EM_PERIODICO;
	}

	public int compare(SubtipoProducao o1, SubtipoProducao o2) {
		if (o1 == null || o2 == null)
			return 0;
		
		if (o1.getNome() == null || o2.getNome() == null)
			return 0;
		
		return o1.getNome().compareToIgnoreCase(o2.getNome());
	}
}
