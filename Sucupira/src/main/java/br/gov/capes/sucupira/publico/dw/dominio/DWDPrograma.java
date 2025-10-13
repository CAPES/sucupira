package br.gov.capes.sucupira.publico.dw.dominio;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import br.gov.capes.arq.util.ValidatorUtil;

@EntidadeRelatorio(nome="Programa")
public class DWDPrograma extends DWDObjeto {
	
	private long id;
	
	@CampoRelatorio(nome="Código do Programa",ordem=1)
	private String codigo;
	
	@CampoRelatorio(nome="Nome do Programa",ordem=0)
	private String nome;
	
	private Long idIes;
	
	@CampoRelatorio(nome="Sigla da IES",ordem=3)
	private String siglaIes;
	
	private Long idAreaAvaliacao;
	
	private String areaAvaliacao;
	
	@CampoRelatorio(nome="Nome da IES",ordem=2)
	private String nomeIes;
	
	private String idAreaConhecimento;
	
	private String nomeAreaConhecimento;
	
	@CampoRelatorio(nome="UF",ordem=4)
	private String uf;
	
	/** 
	 * Retorna a Descrição do programa de pós-graduação
	 * 
	 * @return
	 */
	public String getDescricao() {
		
		if(  ValidatorUtil.isEmpty(getNome()) && ValidatorUtil.isEmpty(getCodigo()) ) {
			return "";
		}
		if( ! ValidatorUtil.isEmpty(getNome()) && ! ValidatorUtil.isEmpty(getCodigo()) ) {
			return getNome() + " (" + getCodigo() + ")";
		}
		
		if( ! ValidatorUtil.isEmpty(getNome())  ) {
			return getNome();
		}
		
		if( ! ValidatorUtil.isEmpty(getCodigo())  ) {
			return getCodigo();
		}
		
		return "";
		
	}
	
	public String descricaoIes(){
		String nomeSigla = "";
		if(!isEmpty(getNomeIes()))
			nomeSigla += getNomeIes();
		if(!isEmpty(getSiglaIes()))
			nomeSigla += " ("+getSiglaIes()+")";
		return nomeSigla;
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

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public Long getIdIes() {
		return idIes;
	}

	public void setIdIes(Long idIes) {
		this.idIes = idIes;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public Long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(Long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getNomeAreaConhecimento() {
		return nomeAreaConhecimento;
	}

	public void setNomeAreaConhecimento(String nomeAreaConhecimento) {
		this.nomeAreaConhecimento = nomeAreaConhecimento;
	}

	public String getUf() {
		return uf;
	}

	public void setUf(String uf) {
		this.uf = uf;
	}

	@Override
	public Object getChave() {
		return id;
	}

	public String getIdAreaConhecimento() {
		return idAreaConhecimento;
	}

	public void setIdAreaConhecimento(String idAreaConhecimento) {
		this.idAreaConhecimento = idAreaConhecimento;
	}
	
}
