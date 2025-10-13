package br.gov.capes.comum.ppg_gestao.adapter.dominio;

import java.util.Date;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface TipoSituacaoAdapter extends IAdapterDominioLog{
	
	public String getDenominacao();

	public void setDenominacao(String denominacao);

	public char getFinalidade();

	public void setFinalidade(char finalidade);

	public Date getDataInicio();

	public void setDataInicio(Date dataInicio);

	public Date getDataFim();

	public void setDataFim(Date dataFim);

	public Integer getPeso();

	public void setPeso(Integer peso);
	
	public boolean isDesativado();
	
	public boolean isEmDesativacao();
	
	public boolean isEmDesativacaoOuDesativado();
	
	public boolean isEmProjeto();
	
	public boolean isEmFuncionamento();
	
	public boolean isPerdaEficacia();
	
	public boolean isVisibilidade();

	public void setVisibilidade(boolean visibilidade);
	
	public long EM_FUNCIONAMENTO();
	
	public long PROJETO();
	
	public long DESATIVADO();
	
	public long CADASTRO_EM_ANDAMENTO();
	
	public long EM_DESATIVACAO(); 
	
}