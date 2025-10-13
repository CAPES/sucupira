package br.gov.capes.sucupira.pcn.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * Representa uma produção intelectual da proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_producao_docente", schema="ppg_pcn")
public class PropostaProducao implements PersistDBLog{
	
	public static int ANO_LIMITE_ACADEMICO = 5;
	
	public static int ANO_LIMITE_PROFISSIONAL = 5;
	
	public static int PRODUCOES_LIMITE_DESTAQUE = 5;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_producao_docente", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_producao_docente")
	private long id;
	
	/** Representa a proposta pelo Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_docente")
	private PropostaDocente docente;
	
	/** Representa o tipo de produção intelectual */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_producao")
	private TipoProducao tipo;
	
	/** Representa o sub tipo de produção intelectual */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_subtp_producao")
	private SubtipoProducao subtipo;
	
	/** Representa o nome da produção */
	@Column(name="nm_producao")
	private String nome;
	
	/** Representa a data referente a produção */
	@Column(name="dt_producao")
	private Date data;
	
	/** Indica o destaque em relação a produção */
	@Column(name="in_destaque")
	private boolean destaque;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa os itens em lista de produção */
	@Transient
	private List<PropostaItemValorProducao> itens;
	
	@Transient
	private VeiculoPublicacaoAdapter veiculo;
	
	@Transient
	private Map<String, String> campoValores;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		docente = new PropostaDocente();
		tipo = new TipoProducao();
		subtipo = new SubtipoProducao();
		itens = new ArrayList<PropostaItemValorProducao>();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaDocente getDocente() {
		return docente;
	}

	public void setDocente(PropostaDocente docente) {
		this.docente = docente;
	}

	public TipoProducao getTipo() {
		return tipo;
	}

	public void setTipo(TipoProducao tipo) {
		this.tipo = tipo;
	}

	public SubtipoProducao getSubtipo() {
		return subtipo;
	}

	public void setSubtipo(SubtipoProducao subtipo) {
		this.subtipo = subtipo;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public boolean isDestaque() {
		return destaque;
	}

	public void setDestaque(boolean destaque) {
		this.destaque = destaque;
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

	public List<PropostaItemValorProducao> getItens() {
		return itens;
	}
	
	public Map<Long,PropostaItemValorProducao> getItensMap() {
		Map<Long,PropostaItemValorProducao> mapa = new HashMap<Long, PropostaItemValorProducao>();
		
		if(itens != null){
			for(PropostaItemValorProducao item : itens)
				mapa.put(item.getItemFormulario().getId(), item);
		}
		
		return mapa;
	}
	
	public void setItens(List<PropostaItemValorProducao> itens) {
		this.itens = itens;
	}

	public VeiculoPublicacaoAdapter getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacaoAdapter veiculo) {
		this.veiculo = veiculo;
	}

	public Map<String, String> getCampoValores() {
		return campoValores;
	}

	public void setCampoValores(Map<String, String> campoValores) {
		this.campoValores = campoValores;
	}
	
	public String getReferencia(){
		String referencia = new String();
		
		if(ValidatorUtil.isNotEmpty(tipo))
			referencia += tipo.getNome() + "; ";
		
		if(ValidatorUtil.isNotEmpty(subtipo))
			referencia += subtipo.getNome() + "; ";
		
		referencia += nome + "; ";
		
		referencia += CalendarUtil.format(data, "dd/MM/yyyy") + "; ";
		
		referencia += (destaque ? "Sim" : "Não") + "; ";
		
		if(ValidatorUtil.isNotEmpty(campoValores)){
			if(ValidatorUtil.isNotEmpty(campoValores.get("NATUREZA")) && !campoValores.get("NATUREZA").equals("null"))
				referencia += campoValores.get("NATUREZA") + "; ";
			
			if(veiculo != null)
				referencia += veiculo.getIdentificadorTitulo() + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("NOME-DA-EDITORA")) && !campoValores.get("NOME-DA-EDITORA").equals("null"))
				referencia += campoValores.get("NOME-DA-EDITORA") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("CIDADE")) && !campoValores.get("CIDADE").equals("null"))
				referencia += campoValores.get("CIDADE") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("VOLUME")))
				referencia += campoValores.get("VOLUME") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("FASCICULO")))
				referencia += campoValores.get("FASCICULO") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("SERIE")))
				referencia += campoValores.get("SERIE") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("PAGINA-INICIAL")) && ValidatorUtil.isNotEmpty(campoValores.get("PAGINA-FINAL")))
				referencia += campoValores.get("PAGINA-INICIAL") + "-" + campoValores.get("PAGINA-FINAL") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("IDIOMA")) && !campoValores.get("IDIOMA").equals("null"))
				referencia += campoValores.get("IDIOMA") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("MEIO-DE-DIULGACAO")) && !campoValores.get("MEIO-DE-DIULGACAO").equals("null"))
				referencia += campoValores.get("MEIO-DE-DIULGACAO") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("HOME-PAGE-DO-TRABALHO")) && !campoValores.get("HOME-PAGE-DO-TRABALHO").equals("null"))
				referencia += campoValores.get("HOME-PAGE-DO-TRABALHO") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("Observação")) && !campoValores.get("Observação").equals("null"))
				referencia += campoValores.get("Observação") + "; ";
			
			if(ValidatorUtil.isNotEmpty(campoValores.get("DOI")) && !campoValores.get("DOI").equals("null"))
				referencia += campoValores.get("DOI") + "; ";
		}
		
		return referencia;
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
		
		if(obj instanceof PropostaProducao)
			if(this.getId() != 0)
				return ((PropostaProducao)obj).getId() == this.getId();
		
		return false;
	}
	
}