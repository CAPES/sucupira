package br.gov.capes.sucupira.lattes.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAttribute;

import org.apache.commons.beanutils.PropertyUtils;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.lattes.dao.CurriculoDao;
import br.gov.capes.sucupira.lattes.dominio.AutorProducaoLattes;
import br.gov.capes.sucupira.lattes.dominio.CurriculoLattes;
import br.gov.capes.sucupira.lattes.dominio.ProducaoLattes;
import br.gov.capes.sucupira.lattes.exception.LeituraCurriculoLattesException;
import br.gov.capes.sucupira.lattes.exception.MensagemExceptionLattes;
import br.gov.capes.sucupira.webservice.lattes.ServiceCurriculoLattes;
import br.gov.capes.sucupira.webservice.lattes.dominio.AUTORES;
import br.gov.capes.sucupira.webservice.lattes.dominio.CURRICULOVITAE;
import br.gov.capes.sucupira.webservice.lattes.dominio.DEMAISTIPOSDEPRODUCAOBIBLIOGRAFICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.DEMAISTIPOSDEPRODUCAOTECNICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.PRODUCAOARTISTICACULTURAL;

/**
 * Responsável por realizar a leitura de um Currículo Lattes.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class LeitorCurriculoLattes extends AbstractMBean{
	
	@Inject
	private FormularioHelper formularioHelper;
	
	private JAXBContext contexto;
	
	private SucupiraTempFile file;
	
	private long idArea;
	
	@Inject
	private ServiceCurriculoLattes serviceLattes;
	
	public LeitorCurriculoLattes() throws JAXBException{
		contexto = JAXBContext.newInstance("br.gov.capes.sucupira.webservice.lattes.dominio");
	}
	
	private void iniciar() throws JAXBException{
		formularioHelper.inicializa();
	}
	
	public String getXMLCurriculoLattes(Long idPessoa) throws LeituraCurriculoLattesException, DAOException, ConfiguracaoAmbienteException{
		return getCurriculoLattes(idPessoa).getXmlCurriculo();
	}
	
	public List<ProducaoLattes> getProducoesLattes(CurriculoLattes curriculo, Integer ano, long idArea) throws Exception{
		List<ProducaoLattes> producoesLattes = new ArrayList<ProducaoLattes>();
		
		this.idArea = idArea;
		
		if(ValidatorUtil.isEmpty(curriculo))
			throw new LeituraCurriculoLattesException(MensagemExceptionLattes.DOCENTE_SEM_CURRICULO_SUCUPIRA);
		
		curriculo = getDao(CurriculoDao.class).findCurriculoCompleto(curriculo.getId());
		
		producoesLattes = read(curriculo, ano.toString());
		
		return producoesLattes;
	}
	
	public List<Producao> getProducoes(IdentificadorRegistradoPre identificadorPre, Integer ano) throws Exception{
		CurriculoLattes curriculo = new CurriculoLattes();
		
		StringBuffer xml = new StringBuffer();
		
		String idLattes = serviceLattes.getService().getIdentificadorCNPq(identificadorPre.getNumero());
		
		if(ValidatorUtil.isEmpty(idLattes))
			throw new LeituraCurriculoLattesException(MensagemExceptionLattes.USUARIO_SEM_CURRICULO_PLATAFORMA_LATTES);
		
		try {
			xml = serviceLattes.getService().getXMLCurriculoLattes(idLattes);
			
			if(ValidatorUtil.isEmpty(xml) || ValidatorUtil.isEmpty(xml.toString()))
				throw new LeituraCurriculoLattesException(MensagemExceptionLattes.NAO_FOI_POSSIVEL_RECUPERAR_CURRICULO);
			
			curriculo.setXmlCurriculo(xml.toString());
		} catch (Exception e) {
			throw new LeituraCurriculoLattesException(e);
		}
		
		List<ProducaoLattes> producoesLattes = read(curriculo, ano.toString());
		
		if(ValidatorUtil.isEmpty(producoesLattes))
			throw new LeituraCurriculoLattesException(MensagemExceptionLattes.DOCENTE_SEM_PRODUCOES_ANO_INFORMADO);
		
		List<Producao> producoes = new ArrayList<Producao>();
		
		if(ValidatorUtil.isNotEmpty(producoesLattes))
			for(ProducaoLattes p : producoesLattes)
				producoes.add(p.getProducao());
		
		return producoes;
	}
	
	private List<ProducaoLattes> read(CurriculoLattes curriculo, String ano) throws Exception{
		iniciar();
		
		List<ProducaoLattes> producoes = new ArrayList<ProducaoLattes>(); 
		
		Unmarshaller u = contexto.createUnmarshaller();
		
		CURRICULOVITAE root = (CURRICULOVITAE) u.unmarshal(new ByteArrayInputStream(curriculo.getXmlCurriculo().getBytes("ISO-8859-1")));
		
		if(root != null){
			if(ValidatorUtil.isEmpty(curriculo.getGrafiaReferenciaBibliografica()))
				curriculo.setGrafiaReferenciaBibliografica(root.getDADOSGERAIS().getNOMEEMCITACOESBIBLIOGRAFICAS());
			
			producoes.addAll(recuperarProducoes(root.getPRODUCAOBIBLIOGRAFICA(), ano));
			producoes.addAll(recuperarProducoes(root.getPRODUCAOTECNICA(), ano));
			
			if(root.getOUTRAPRODUCAO() != null && !root.getOUTRAPRODUCAO().getPRODUCAOARTISTICACULTURAL().isEmpty())
				for(PRODUCAOARTISTICACULTURAL p : root.getOUTRAPRODUCAO().getPRODUCAOARTISTICACULTURAL())
					producoes.addAll(recuperarProducoes(p, ano));
		}else{
			throw new LeituraCurriculoLattesException(MensagemExceptionLattes.DOCENTE_SEM_PRODUCOES_ANO_INFORMADO);
		}
		
		if(ValidatorUtil.isNotEmpty(producoes))
			for(ProducaoLattes p : producoes)
				p.setCurriculo(curriculo);
		
		return producoes;
	}
	
	private CurriculoLattes getCurriculoLattes(Long idPessoa) throws LeituraCurriculoLattesException {
		Pessoa pessoa = getDao(PessoaDao.class).findByPrimaryKey(Pessoa.class, idPessoa);
		
		if(ValidatorUtil.isEmpty(pessoa))
			throw new LeituraCurriculoLattesException(MensagemExceptionLattes.PESSOA_NAO_EXISTE_SUCUPIRA);
		
		CurriculoLattes curriculo = getDao(CurriculoDao.class).findCurriculoCompletoByPessoa(pessoa.getId());
		
		if(ValidatorUtil.isEmpty(curriculo) || ValidatorUtil.isEmpty(curriculo.getXmlCurriculo()))
			throw new LeituraCurriculoLattesException(MensagemExceptionLattes.DOCENTE_SEM_CURRICULO_SUCUPIRA);
		
		return curriculo;
	}

	/**
	 * Recupera as produções do docente baseado no tipo de produção
	 * 
	 * @param producaoTipo
	 * @return
	 * @throws Exception
	 */
	private List<ProducaoLattes> recuperarProducoes(Object producaoTipo, String ano) throws Exception {
		List<ProducaoLattes> prodsP = new ArrayList<ProducaoLattes>();
		
		if(producaoTipo != null ){
			
			for(Field f : producaoTipo.getClass().getDeclaredFields()){
				
				Object value = PropertyUtils.getProperty(producaoTipo, f.getName().toUpperCase());
				
				/* Verifica se o valor do atributo é diferente de null */
				if(value != null) {
					
					/* Se for uma lista, então ja importo as produções */
					if(value instanceof ArrayList<?>){
						for(Object e : (( List<?>) value)){
							
							if(e instanceof DEMAISTIPOSDEPRODUCAOTECNICA || e instanceof DEMAISTIPOSDEPRODUCAOBIBLIOGRAFICA){
								tratarCampoInterno(e,prodsP,ano);
							}else{
								ProducaoLattes producao = gerarProducao(e, ano);
								
								if(producao != null)
									prodsP.add(producao);
							}
							
						}
					}else{
						tratarCampoInterno(value,prodsP,ano);
					}
				}
			}
		}
		
		return prodsP;
	}
	
	private String getTextoXmlDetalhamento(Object e) throws Exception{
		try {
			String conteudo = new String();
			file = new SucupiraTempFile();
			
			for(Field field : e.getClass().getDeclaredFields()){
				if(field.getName().toUpperCase().contains("DETALHAMENTO")){
					Object valor = PropertyUtils.getProperty(e, field.getName().toUpperCase());
					
					Marshaller marshaller = contexto.createMarshaller();
					marshaller.marshal(valor, file);
					
					@SuppressWarnings("resource")
					Scanner scanner = new Scanner(file, "UTF-8");
					
					while(scanner.hasNextLine())
						conteudo = scanner.nextLine().replace("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>", "");
					
					break;
				}
			}
			
			return conteudo;
		} finally {
			file.delete();
		}
		
	}
	
	private void tratarCampoInterno(Object value,List<ProducaoLattes> prodsP,String ano) throws Exception{
		/* Se não for uma lista, então procuro as as listas de produções */
		for(Field fInterno : value.getClass().getDeclaredFields()){
			
			Object innerValue = PropertyUtils.getProperty(value, fInterno.getName().toUpperCase());
			
			if(innerValue != null && (innerValue instanceof ArrayList<?>) ){
				for(Object e : (( List<?>) innerValue)){
					ProducaoLattes producao = gerarProducao(e, ano);
					
					if(producao != null)
						prodsP.add(producao);
				}
			}else if(innerValue != null && !(innerValue instanceof ArrayList<?>)){
				tratarCampoInterno(innerValue, prodsP, ano);
			}
		}
	}
	
	/**
	 * Responsável por montar a produção buscando os dados presentes no xml
	 * 
	 * @param e
	 * @param ano
	 * @return
	 * @throws Exception
	 */
	private ProducaoLattes gerarProducao(Object e, String ano) throws Exception {
		ProducaoLattes producaoLattes = null;
		
		if(!formularioHelper.getMapTipoSubTipo().containsKey(e.getClass()))
			return producaoLattes;
		
		FormularioProducao formProducao = formularioHelper.getFormularioByProducaoLattes(e, idArea, ano);
		
		if(formProducao == null)
			return producaoLattes;
		
		String strAnoProducao = recuperarValor(e, null, "ANOPRODUCAO",true);
		if(strAnoProducao == null || !strAnoProducao.equals(ano))
			return producaoLattes;
		
		String strNmProducao = recuperarValor(e, null, "NOMEPRODUCAO",true);
		if(strNmProducao == null || strNmProducao.trim().equals(""))
			return producaoLattes;
		
		String idProducaoLattes = recuperarValor(e, null, "SEQUENCIAPRODUCAO",true);
		if(idProducaoLattes == null || idProducaoLattes.trim().equals(""))
			return producaoLattes;
		
		for(ItemFormularioProducao item : formProducao.getItens()){
			if(item.getCampoLattes() != null && !item.getCampoLattes().isEmpty()){
				setValorItem(item, recuperarValor(e, null, item.getCampoLattes().trim().toUpperCase()));
			}
		}
		
		producaoLattes = new ProducaoLattes();
		producaoLattes.inicializa();
		
		producaoLattes.setAno(Integer.parseInt(ano));
		producaoLattes.setTitulo(strNmProducao);
		producaoLattes.setCdSeqProdLattes(Long.parseLong(idProducaoLattes)+"");
		producaoLattes.setXmlProducao(getTextoXmlDetalhamento(e));
		producaoLattes.setTipo(formProducao.getTipo());
		producaoLattes.setSubtipo(formProducao.getSubtipo());
		producaoLattes.setAutoresLattes(recuperarAutores(e));
		producaoLattes.setFormulario(formProducao);
		producaoLattes.populaProducaoIntelectual();
		
		return producaoLattes;
	}
	
	/**
	 * Responsável por settar o valor do item
	 * 
	 * @param item
	 * @param valor
	 * @throws Exception
	 */
	private void setValorItem(ItemFormularioProducao item, String valor) throws Exception {
		item.setValor("");
		
		if(item.getTipoDado().isAutocomplete()){
			List<SelectItem> itens = formularioHelper.getItens(item, valor);

			if(!isEmpty(itens)){
				SelectItem selectItem = itens.get(0);
				item.setIdValor((long) selectItem.getValue());
				item.setValor(selectItem.getLabel());
			}
		}else if(item.getTipoDado().isCombo()){
			if(!isEmpty(valor)){
				List<SelectItem> itens = formularioHelper.getItens(item, valor);
				
				if(!isEmpty(itens)){
					for (SelectItem selItem : itens) {
						if(StringUtil.toAscii(String.valueOf(selItem.getLabel())).equalsIgnoreCase(valor.replace("_", " "))){
							item.setIdValor((long) selItem.getValue());
							item.setValor(selItem.getLabel());
							break;
						}
					}
				}
			}
		} else if(item.getTipoDado().isData()){
			item.setValorData(CalendarUtil.criarData(valor));
		}else{
			if(!isEmpty(valor))
				item.setValor(valor);
		}
	}

	/**
	 * Recupera os autores das produções
	 * 
	 * @param e
	 * @return
	 * @throws IllegalAccessException
	 * @throws InvocationTargetException
	 * @throws UnsupportedEncodingException 
	 */
	private List<AutorProducaoLattes> recuperarAutores(Object e) throws IllegalAccessException, InvocationTargetException, UnsupportedEncodingException {
		try {
		
			@SuppressWarnings("unchecked")
			List<AUTORES> autoresDTO = (List<AUTORES>) PropertyUtils.getProperty(e, "AUTORES");
			
			if(autoresDTO == null)
				return null;
			
			List<AutorProducaoLattes> autoresSucupira = new ArrayList<AutorProducaoLattes>();
			for(AUTORES aDTO : autoresDTO){
				AutorProducaoLattes autorLattes = new AutorProducaoLattes();
				if(!(aDTO.getORDEMDEAUTORIA() != null &&
				        ("et al".equalsIgnoreCase(aDTO.getORDEMDEAUTORIA()) || "et al.".equalsIgnoreCase(aDTO.getORDEMDEAUTORIA())))) {
					autorLattes.setNome(aDTO.getNOMECOMPLETODOAUTOR().toUpperCase());
					autorLattes.setCodigoLattes(aDTO.getNROIDCNPQ());
					autorLattes.setNumeroOrdem(new Integer(aDTO.getORDEMDEAUTORIA()));	
					autorLattes.setAbreviatura(StringUtil.toAsciiAndUpperCase(aDTO.getNOMEPARACITACAO()));
					autorLattes.setIdentificadorRegistrado(StringUtil.toAsciiAndUpperCase(aDTO.getCPF()));
					autorLattes.populaAutor();
					
					if(!containsAutor(autoresSucupira,autorLattes))
						autoresSucupira.add(autorLattes);
				}
				
				
			}
			
			return autoresSucupira;
		} catch (NoSuchMethodException e1) {
			return null;
		}
	}
	
	private boolean containsAutor(List<AutorProducaoLattes> autores, AutorProducaoLattes autor){
		for(AutorProducaoLattes a : autores){
			if(a.getNome() != null && a.getAbreviatura() != null && autor.getNome() != null && autor.getAbreviatura() != null && a.getNome().equals(autor.getNome()) && a.getAbreviatura().equals(autor.getAbreviatura()))
				return true;
			else if(a.getNome() != null && autor.getNome() != null && a.getNome().equals(autor.getNome()))
				return true;
			else if(a.getAbreviatura() != null && autor.getAbreviatura() != null && a.getAbreviatura().equals(autor.getAbreviatura()))
				return true;
		}
		return false;
	}

	/**
	 * Responsável por recuperar os valores de produção
	 * 
	 * @param e
	 * @param field
	 * @param campoLattes
	 * @return
	 * @throws InvocationTargetException
	 * @throws IllegalAccessException
	 */
	private String recuperarValor(Object e, Field field, String campoLattes) throws InvocationTargetException, IllegalAccessException {
		return recuperarValor(e, field, campoLattes, false);
	}
	
	/**
	 * Responsável recuperar o valor do item do formulário, baseado no campoLattes
	 * 
	 * @param e
	 * @param field
	 * @param campoLattes
	 * @return
	 * @throws InvocationTargetException
	 * @throws IllegalAccessException
	 */
	private String recuperarValor(Object e, Field field, String campoLattes,boolean usarAssinaturaCampo) throws InvocationTargetException, IllegalAccessException {
		
		String valorItemLattes = campoLattes;
		
		try{
			if(e == null)
				return null;

			if(field != null)
				e = PropertyUtils.getProperty(e, field.getName().toUpperCase());
			
			if(e == null)
				return null;
			
			if(!usarAssinaturaCampo){
				for(Field fProducao : e.getClass().getDeclaredFields()){
					XmlAttribute annotation = fProducao.getAnnotation(XmlAttribute.class);
					if(annotation != null && campoLattes.trim().toUpperCase().equals(annotation.name().trim().toUpperCase())){
						valorItemLattes = fProducao.getName();						
						return StringUtil.unescapeHTML( (String) PropertyUtils.getProperty(e, valorItemLattes.toUpperCase()) );												
					}
				}
			}else{				
				return StringUtil.unescapeHTML( (String)  PropertyUtils.getProperty(e, campoLattes) );				
			}
			
			
			throw new NoSuchMethodException();
			
		
		}catch(NoSuchMethodException exception){
			
			String valor = null;
			
			if(e instanceof String)
				return valor;
			
			for(Field fProducao : e.getClass().getDeclaredFields()){
				if(!fProducao.getType().equals(String.class) && !fProducao.getType().equals(List.class))
					valor = recuperarValor(e, fProducao, campoLattes,usarAssinaturaCampo);
				
				if(valor != null)
					break;
			}
			
			return valor;
		}catch (Exception e1){
			throw e1;
		}
	}
	
}