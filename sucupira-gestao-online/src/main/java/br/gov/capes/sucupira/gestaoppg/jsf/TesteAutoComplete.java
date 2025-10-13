package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * Classe responsável por realizar operações que envolvem os testes do autocomplete
 * 
 * @author Mário Melo
 *
 */
@Named
@SessionScoped
public class TesteAutoComplete extends AbstractSucupiraMBean{
	
	private UsuarioSucupira usuarioSelecionado = new UsuarioSucupira();
	
	public List<SelectItem> listaUsuarios(String valor){
		
		List<SelectItem> usuarios = new ArrayList<SelectItem>();
		
		usuarios.add(new SelectItem(1L,"Teste1"));
		usuarios.add(new SelectItem(2L,"Teste2"));
		usuarios.add(new SelectItem(3L,"Teste3"));
		usuarios.add(new SelectItem(4L,"Teste4"));
		usuarios.add(new SelectItem(5L,"Teste5"));
		usuarios.add(new SelectItem(6L,"Teste6"));
		
		return usuarios;
	}

	public String acao(){
		
		getCurrentRequest();
		
		return null;
	}
	
	public void suggestMethod(String valor){
		
	}
	
	public String[] getLocations() {
	      return new String[] {
	    		  "Abari", "Absurdsvanj", "Adjikistan", "Afromacoland",
	    		  "Agrabah", "Agaria", "Aijina", "Ajir", "Al-Alemand",
	    		  "Al Amarja", "Alaine", "Albenistan", "Aldestan",
	    		  "Al Hari", "Alpine Emirates", "Altruria",
	    		  "Allied States of America", "BabaKiueria", "Babalstan",
	    		  "Babar's Kingdom","Backhairistan", "Bacteria",
	    		  "Bahar", "Bahavia", "Bahkan", "Bakaslavia",
	    		  "Balamkadar", "Baki", "Balinderry", "Balochistan",
	    		  "Baltish", "Baltonia", "Bataniland, Republic of",
	    		  "Bayview", "Banania, Republica de", "Bandrika",
	    		  "Bangalia", "Bangstoff", "Bapetikosweti", "Baracq",
	    		  "Baraza", "Barataria", "Barclay Islands",
	    		  "Barringtonia", "Bay View", "Basenji",
	      };
	   }
	
	public void listener1(ActionEvent e){
		usuarioSelecionado.setLogin("Passou pelo Listener 1");
	}
	
	public void listener2(){
		usuarioSelecionado.setLogin("Passou pelo Listener 2");
	}
	
	public void listener3 (AjaxBehaviorEvent event) {
		usuarioSelecionado.setLogin("Passou pelo Listener 3");
	}
	
	public void changeListener(ValueChangeEvent e){
		usuarioSelecionado.setLogin("Passou pelo changeListener");
	}
	
	public UsuarioSucupira getUsuarioSelecionado() {
		return usuarioSelecionado;
	}

	public void setUsuarioSelecionado(UsuarioSucupira usuarioSelecionado) {
		this.usuarioSelecionado = usuarioSelecionado;
	}
}
