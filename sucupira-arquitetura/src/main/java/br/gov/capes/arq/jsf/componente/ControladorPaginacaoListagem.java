package br.gov.capes.arq.jsf.componente;

import java.util.ArrayList;
import java.util.Collection;

import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.jsf.PaginacaoListagem;

@Named
public class ControladorPaginacaoListagem extends AbstractMBean{
	
	public ControladorPaginacaoListagem() {
		super();
		setPaginacao(new PaginacaoListagem(1));
	}
	
	public ControladorPaginacaoListagem(PaginacaoListagem paginacao) {
		super();
		setPaginacao(paginacao);
	}

	/**
	 * Método que direciona para a próxima página da consulta paginada
	 * 
	 * @return
	 */
	public void proximaPagina() throws Exception{
		if (getPaginacao().getPaginaAtual() < getPaginacao().getQuantidadePaginas())
			getPaginacao().setPaginaAtual(getPaginacao().getPaginaAtual()+1);
	}

	/**
	 * Método que direciona para a página anterior da consulta paginada
	 * 
	 * @return
	 */
	public void paginaAnterior() throws Exception{
		if (getPaginacao().getPaginaAtual() > 1)
			getPaginacao().setPaginaAtual(getPaginacao().getPaginaAtual()-1);
	}

	/**
	 * Método que direciona para a primeira página da consulta paginada
	 * 
	 * @return
	 */
	public void primeiraPagina() throws Exception{
		getPaginacao().setPaginaAtual(1);
	}

	/**
	 * Método que direciona para a última página da consulta paginada
	 * 
	 * @return
	 */
	public void ultimaPagina() throws Exception{
		getPaginacao().setPaginaAtual(getPaginacao().getQuantidadePaginas());
	}

	/**
	 * Método responsável pelo contador na consulta
	 * 
	 * @return
	 */
	public String getContadorTelaBusca() {
		
		if(getPaginacao() != null){
			String contador = "%d a %d de %d registro(s)";

			
			int inicioRegistro = 1;
			int fimRegistro = 1;
			int totalRegistros = 1;
			
			if(getPaginacao().getPaginaAtual() == 1){
				fimRegistro = getPaginacao().getPaginaAtual() * getPaginacao().getQuantidadeRegistrosPagina();
				
				if(getPaginacao().getQuantidadeRegistrosPagina() > getPaginacao().getTotalRegistros()){
					fimRegistro = getPaginacao().getTotalRegistros();
					totalRegistros = getPaginacao().getTotalRegistros();
				}else
					totalRegistros = getPaginacao().getTotalRegistros();
			}
			else{
				inicioRegistro = (getPaginacao().getPaginaAtual() - 1) * getPaginacao().getQuantidadeRegistrosPagina() + 1;
				fimRegistro = getPaginacao().getPaginaAtual() * getPaginacao().getQuantidadeRegistrosPagina();
				totalRegistros = getPaginacao().getTotalRegistros();
				
				int ultimaPagina = getPaginacao().getQuantidadePaginas();
				
				if(ultimaPagina == getPaginacao().getPaginaAtual())
					fimRegistro = getPaginacao().getTotalRegistros();
					
			}
			
			return String.format(contador,inicioRegistro,fimRegistro,totalRegistros);
		}
		
		return null;
	}

	/**
	 * Método que Gera uma coleção de SelectItem para popular o combobox.
	 * Representa as páginas existentes
	 * 
	 * @return
	 */
	public Collection<SelectItem> getListaPaginas(){
		Collection<SelectItem> colecao = new ArrayList<SelectItem>();
		if(getPaginacao() != null) {
			for(int i = 1; i<=getPaginacao().getQuantidadePaginas(); i++){
				SelectItem item = new SelectItem();
				item.setValue(i);
				item.setLabel(i+"");
				colecao.add(item);
			}
		}
		
		return colecao;
	}
	
}
