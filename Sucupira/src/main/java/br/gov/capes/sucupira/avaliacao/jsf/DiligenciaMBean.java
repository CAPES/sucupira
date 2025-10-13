package br.gov.capes.sucupira.avaliacao.jsf;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que diz respeito à diligência de uma forma geral
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class DiligenciaMBean extends SucupiraMBean<AbstractDiligencia>{

}
