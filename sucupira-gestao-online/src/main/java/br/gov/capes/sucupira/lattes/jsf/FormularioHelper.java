package br.gov.capes.sucupira.lattes.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemFormularioDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.producao.seletores.SeletorDinamico;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.helper.DescritorSeletorHelper;
import br.gov.capes.sucupira.coletaonline.producao.seletores.validador.DescritorSeletorValidador;
import br.gov.capes.sucupira.webservice.lattes.dominio.APRESENTACAODETRABALHO;
import br.gov.capes.sucupira.webservice.lattes.dominio.ARTESCENICAS;
import br.gov.capes.sucupira.webservice.lattes.dominio.ARTESVISUAIS;
import br.gov.capes.sucupira.webservice.lattes.dominio.ARTIGOPUBLICADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.CAPITULODELIVROPUBLICADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.CARTAMAPAOUSIMILAR;
import br.gov.capes.sucupira.webservice.lattes.dominio.CURSODECURTADURACAOMINISTRADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL;
import br.gov.capes.sucupira.webservice.lattes.dominio.EDITORACAO;
import br.gov.capes.sucupira.webservice.lattes.dominio.LIVROPUBLICADOOUORGANIZADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.MANUTENCAODEOBRAARTISTICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.MAQUETE;
import br.gov.capes.sucupira.webservice.lattes.dominio.MUSICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.ORGANIZACAODEEVENTO;
import br.gov.capes.sucupira.webservice.lattes.dominio.OUTRAPRODUCAOARTISTICACULTURAL;
import br.gov.capes.sucupira.webservice.lattes.dominio.OUTRAPRODUCAOBIBLIOGRAFICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.OUTRAPRODUCAOTECNICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.PARTITURAMUSICAL;
import br.gov.capes.sucupira.webservice.lattes.dominio.PATENTE;
import br.gov.capes.sucupira.webservice.lattes.dominio.PREFACIOPOSFACIO;
import br.gov.capes.sucupira.webservice.lattes.dominio.PROCESSOSOUTECNICAS;
import br.gov.capes.sucupira.webservice.lattes.dominio.PRODUTOTECNOLOGICO;
import br.gov.capes.sucupira.webservice.lattes.dominio.PROGRAMADERADIOOUTV;
import br.gov.capes.sucupira.webservice.lattes.dominio.RELATORIODEPESQUISA;
import br.gov.capes.sucupira.webservice.lattes.dominio.SOFTWARE;
import br.gov.capes.sucupira.webservice.lattes.dominio.TEXTOEMJORNALOUREVISTA;
import br.gov.capes.sucupira.webservice.lattes.dominio.TRABALHOEMEVENTOS;
import br.gov.capes.sucupira.webservice.lattes.dominio.TRABALHOTECNICO;
import br.gov.capes.sucupira.webservice.lattes.dominio.TRADUCAO;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class FormularioHelper extends AbstractMBean{
	
	/** A chave é a classe do DTD e o retorno será um par de valores, onde o primeiro será o 
	 * tipo da produção e o segundo o subtipo  */
	private final Map<Class<?>, Pair<Long, Long>> mapTipoSubTipo = new HashMap<Class<?>, Pair<Long, Long>>();
	
	{
		/* PRODUÇÃO BIBLIOGRÁFICA */
		mapTipoSubTipo.put(TRABALHOEMEVENTOS.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.TRABALHO_EM_ANAIS));
		mapTipoSubTipo.put(TEXTOEMJORNALOUREVISTA.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.ARTIGO_JORNAL_REVISTA) );
		mapTipoSubTipo.put(OUTRAPRODUCAOBIBLIOGRAFICA.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.OUTRO_BIBLIO) );
		mapTipoSubTipo.put(TRADUCAO.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.TRADUCAO) ); 
		mapTipoSubTipo.put(ARTIGOPUBLICADO.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.ARTIGO_EM_PERIODICO) );
		//mapTipoSubTipo.put(ARTIGOACEITOPARAPUBLICACAO.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.ARTIGO_EM_PERIODICO) );
		mapTipoSubTipo.put(LIVROPUBLICADOOUORGANIZADO.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.LIVRO) );
		mapTipoSubTipo.put(CAPITULODELIVROPUBLICADO.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.LIVRO) );
		mapTipoSubTipo.put(PREFACIOPOSFACIO.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.LIVRO) );
		mapTipoSubTipo.put(PARTITURAMUSICAL.class, new Pair<Long, Long>(TipoProducao.BIBLIOGRAFICA, SubtipoProducao.PARTITURA_MUSICAL) );
		
		/* PRODUÇÃO TÉCNICA */
		mapTipoSubTipo.put(DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.DESENVOLVIMENTO_MATERIAL_DIDATICO_INSTRUCIONAL) );
		mapTipoSubTipo.put(SOFTWARE.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.DESENVOLVIMENTO_APLICATIVO) );
		mapTipoSubTipo.put(EDITORACAO.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.EDITORIA) );
		mapTipoSubTipo.put(PRODUTOTECNOLOGICO.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.DESENVOLVIMENTO_DE_PRODUTO) );
		mapTipoSubTipo.put(APRESENTACAODETRABALHO.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.APRESENTACAO_TRABALHO) );
		mapTipoSubTipo.put(TRABALHOTECNICO.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.SERVICOS_TECNICOS) );
		mapTipoSubTipo.put(OUTRAPRODUCAOTECNICA.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.OUTRO_TEC) );
		mapTipoSubTipo.put(CURSODECURTADURACAOMINISTRADO.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.CURSO_TEC_CURTA_DURACAO) );
		mapTipoSubTipo.put(ORGANIZACAODEEVENTO.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.ORGANIZACAO_EVENTO) );
		mapTipoSubTipo.put(PROGRAMADERADIOOUTV.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.PROGRAMA_RADIO_TV) );
		
		mapTipoSubTipo.put(RELATORIODEPESQUISA.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.RELATORIO_PESQUISA) );
		mapTipoSubTipo.put(PROCESSOSOUTECNICAS.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.DESENVOLVIMENTO_TECNICA) );
		mapTipoSubTipo.put(MANUTENCAODEOBRAARTISTICA.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.MANUTENCAO_OBRA_ARTISTICA) );
		mapTipoSubTipo.put(MAQUETE.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.MAQUETE) );
		mapTipoSubTipo.put(CARTAMAPAOUSIMILAR.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.CARTAS_MAPAS_SIMILARES) );
		mapTipoSubTipo.put(PATENTE.class, new Pair<Long, Long>(TipoProducao.TECNICA, SubtipoProducao.PATENTE) );
		
		/* PRODUÇÃO ARTÍSTICA */
		mapTipoSubTipo.put(OUTRAPRODUCAOARTISTICACULTURAL.class, new Pair<Long, Long>(TipoProducao.ARTISTICA, SubtipoProducao.OUTRA_PRODUCAO_CULTURAL) );
		mapTipoSubTipo.put(ARTESCENICAS.class, new Pair<Long, Long>(TipoProducao.ARTISTICA, SubtipoProducao.ARTES_CENICAS) );
		mapTipoSubTipo.put(ARTESVISUAIS.class, new Pair<Long, Long>(TipoProducao.ARTISTICA, SubtipoProducao.ARTES_VISUAIS) );
		mapTipoSubTipo.put(MUSICA.class, new Pair<Long, Long>(TipoProducao.ARTISTICA, SubtipoProducao.MUSICA) );
	}

	/** Representa o mapa de formulário */
	private Map<Pair<Long, Long>, List<FormularioProducao>> mapaFormulario;
	
	private Map<Long, List<ListaValorItemFormulario>> mapaListaValorItem;
	
	public FormularioHelper(){
		inicializa();
	}
	
	public void inicializa(){
		mapaFormulario = getDao(FormularioProducaoDao.class).findFormularios();
		mapaListaValorItem = getDao(ListaValorItemFormularioDao.class).findAllAtivos();
	}
	
	public FormularioProducao getFormularioByProducaoLattes(Object objCampoProducao, long idArea, String ano){
		FormularioProducao form = new FormularioProducao();
		
		for(Pair<Long, Long> p : mapaFormulario.keySet()){
			if(p.equals(mapTipoSubTipo.get(objCampoProducao.getClass()))){	
				if (idArea > 0) {
					for (FormularioProducao formulario : mapaFormulario.get(p)) {
						if (formulario.getAnoReferencia() <= new Integer(ano) && formulario.getAreas() != null ) {
							for (AreaAvaliacao area : formulario.getAreas()) {
								if (area.getId() == idArea) {
									form = formulario;
									break;
								}
							}
						}
					}
				}
				
				if (form.getId() == 0) {
					for (FormularioProducao formulario : mapaFormulario.get(p)) {
						if (formulario.getAnoReferencia() <= new Integer(ano) && formulario.getAreas() == null) {
							form = formulario;
							break;
						}
					}
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(form)){
			//Isso faz com que os Lazys sejam inicializados
			for(ItemFormularioProducao item : form.getItens())
				if(item.getTipoDado().isAutocomplete())
					item.getListaValor().getClasse();
		}
		
		return form.clone();
	}
	
	public FormularioProducao getFormularioByTipoSubtipo(long tipo, long subtipo, long idArea){
		FormularioProducao form = null;
		
		Pair<Long, Long> parTipoSubtipo = new Pair<Long, Long>(tipo, subtipo);
		for(Pair<Long, Long> p : mapaFormulario.keySet()){
			if(p.equals(mapTipoSubTipo.get(parTipoSubtipo))){	
				if (idArea > 0) {
					for (FormularioProducao formulario : mapaFormulario.get(p)) {
						if (formulario.getAreas() != null ) {
							for (AreaAvaliacao area : formulario.getAreas()) {
								if (area.getId() == idArea) {
									form = formulario;
									break;
								}
							}
						}
					}
				}
				
				if (form.getId() == 0) {
					for (FormularioProducao formulario : mapaFormulario.get(p)) {
						if (formulario.getAreas() == null) {
							form = formulario;
							break;
						}
					}
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(form)){
			//Isso faz com que os Lazys sejam inicializados
			for(ItemFormularioProducao item : form.getItens())
				if(item.getTipoDado().isAutocomplete())
					item.getListaValor().getClasse();
		}
		
		return form;
	}
	
	public List<SelectItem> getItens(ItemFormularioProducao item, String valor) throws Exception{
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		if(item.getTipoDado().isAutocomplete()){
			AbstractSeletor seletor = getSeletorAutoComplete(item.getListaValor());
			itens = seletor.listaItens(valor);
		}else if(item.getTipoDado().isCombo()){
			itens = getValoresCombo(item);
		}
		
		return itens;
	}
	
	/**
	 * Responsável por recuperar o valores de um item no combo
	 * 
	 * @param item
	 * @return
	 * @throws Exception
	 */
	public AbstractSeletor getSeletorAutoComplete(ListaValorItem lista) throws Exception{
		
		if (Class.forName(lista.getClasse()).isInstance(new SeletorDinamico(null))) {
			ListaValorItemFormulario item = lista.getListaValoresItemFormulario().get(0);
			
			DescritorSeletor base = DescritorSeletorHelper.parseStringToDescritor(item.getValor());
			
			DescritorSeletorValidador validador = new DescritorSeletorValidador();
			validador.valida(base);
			
			SeletorDinamico seletor = new SeletorDinamico(base);
			seletor = getInjecaoBean(seletor);
			return seletor;
		}
		
		return getMetodoAutoComplete(lista.getClasse());
	}
	
	/**
	 * Responsável por recuperar o valores de um item no combo
	 * 
	 * @param item
	 * @return
	 * @throws Exception
	 */
	public AbstractSeletor getMetodoAutoComplete(String classe) throws Exception{
		AbstractSeletor seletor = (AbstractSeletor) BeanUtil.getBean(Class.forName(classe));
		return seletor;
	}
	
	public List<SelectItem> getValoresCombo(ItemFormularioProducao item) throws Exception{
		if(item.getTipoDado() != null &&  item.getTipoDado().isCombo()){
			if(item.getListaValor().getTipoDado().getClasse() != null)
				return ((AbstractSeletor)getMBean(Class.forName(item.getListaValor().getTipoDado().getClasse()))).listaItens(null);
			else
				return toSelectItens(mapaListaValorItem.get(item.getListaValor().getId()), "id", "valor");
		}
		
		return null;
	}

	public Map<Class<?>, Pair<Long, Long>> getMapTipoSubTipo() {
		return mapTipoSubTipo;
	}

	public Map<Pair<Long, Long>, List<FormularioProducao>> getMapaFormulario() {
		return mapaFormulario;
	}
	
}