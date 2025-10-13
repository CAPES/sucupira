package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import br.gov.capes.comum.ppg_gestao.adapter.dominio.SociedadeAdapter;

public class SociedadeCientifica implements SociedadeAdapter {

	private long id;
	private String nome;
	private String sigla;
	
	public SociedadeCientifica() {
		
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
	public String getSigla() {
		return sigla;
	}
	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return null;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return null;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		
	}
	
}
