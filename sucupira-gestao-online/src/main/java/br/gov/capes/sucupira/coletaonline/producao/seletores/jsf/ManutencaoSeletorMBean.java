package br.gov.capes.sucupira.coletaonline.producao.seletores.jsf;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.persistence.Column;
import javax.persistence.Entity;

import org.reflections.Reflections;
import org.reflections.scanners.SubTypesScanner;
import org.reflections.scanners.TypeAnnotationsScanner;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemDao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorListaValorItem;
import br.gov.capes.sucupira.coletaonline.producao.seletores.SeletorDinamico;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dao.SeletorDinamicoDao;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ClausulaSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.EOperadorComparacao;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ETipoClausula;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ProjecaoSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.helper.DescritorSeletorHelper;
import br.gov.capes.sucupira.coletaonline.producao.seletores.validador.DescritorSeletorValidador;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

@SucupiraScoped
public class ManutencaoSeletorMBean extends AbstractMBean{

	private static final String FORM = "/gestao_gerente_dti/seletor/formSeletor";

	private static final String LIST = "/gestao_gerente_dti/seletor/listagemSeletor";

	private String tipoSeletor;

	private String atributoSeletor;

	private DescritorSeletor consulta;

	private String query;

	private List<Object[]> resultado;

	private Object autocompleteId;

	private Object autocomplete;

	private List<ListaValorItem> seletores;

	private ListaValorItem obj;

	private boolean seletorDinamico;

	@Inject
	private SeletorDinamicoDao dao;

	@Inject
	private ListaValorItemDao daoListaValorItem;

	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;

	@Inject
	private DescritorSeletorValidador validador;

	@EJB
	private ProcessadorListaValorItem processador;

	@PostConstruct
	private void init() throws NegocioException {
		obj = new ListaValorItem();

		tipoSeletor = "";
		atributoSeletor = "";
		consulta = new DescritorSeletor();
		seletorDinamico = true;

		if (isExisteParametro("seletor")) {
			obj = daoListaValorItem.findByPrimaryKey(ListaValorItem.class, getParameterLong("seletor"));

			ListaValorItemFormulario item = obj.getListaValoresItemFormulario().iterator().next();

			if (item.getClasse().equals(SeletorDinamico.class.getName())) {
				consulta = DescritorSeletorHelper.parseStringToDescritor(item.getValor());

				tipoSeletor = consulta.getClasse();
			} else {
				ListaMensagemUtil.addMensagemErro("O caso de uso é apenas para seletores dinâmicos. Por essa motivo, os campos aparecem dasabilitados.");
				seletorDinamico = false;
			}
		} else {

			controladorPaginacao.setPaginacao(new PaginacaoListagem(1));

			seletores = daoListaValorItem.findAllByTipo(TipoDadoItemFormulario.AUTOCOMPLETE, controladorPaginacao.getPaginacao());
		}
	}

	public boolean isDesabilitaCampos() {
		return !seletorDinamico || ValidatorUtil.isNotEmpty(obj);
	}

	public List<SelectItem> getTipos() {

         Set<Class<?>> listaEntidades = new HashSet<>();

		listaEntidades.addAll(new Reflections(new ConfigurationBuilder()
				.setUrls(ClasspathHelper.forPackage("br.gov.capes.sucupira"))
				.setScanners(new SubTypesScanner(false), new TypeAnnotationsScanner())).getTypesAnnotatedWith(Entity.class));

		listaEntidades.addAll(new Reflections(new ConfigurationBuilder()
				.setUrls(ClasspathHelper.forPackage("br.gov.capes.corporativo"))
				.setScanners(new SubTypesScanner(false), new TypeAnnotationsScanner())).getTypesAnnotatedWith(Entity.class));

		if (ValidatorUtil.isNotEmpty(listaEntidades)) {

			List<Class<?>> classes = new ArrayList<>(listaEntidades);

			Collections.sort(classes, new Comparator<Class<?>>() {
				@Override
				public int compare(Class<?> o1, Class<?> o2) {
					return o1.getName().compareToIgnoreCase(o2.getName());
				}
			});

			return ComboBoxUtil.toSelectItens(classes, "name", "name");
		}

		return null;
	}

	public String adicionaBase(AjaxBehaviorEvent e) {

		if (ValidatorUtil.isNotEmpty(tipoSeletor)) {
			consulta = new DescritorSeletor(tipoSeletor);

			List<Field> fields = getAtributosValidos(tipoSeletor);

			for (Field f : fields) {
				consulta.getProjecao().add(new ProjecaoSeletor(f.getName()));
			}

		}

		return null;
	}

	public String adicionaAtributo() {

		boolean existe = false;
		for (int i = 0 ; i < consulta.getClausulas().size() ; i++) {
			if (consulta.getClausulas().get(i).getAtributo().equalsIgnoreCase(atributoSeletor)) {
				existe = true;
				break;
			}
		}

		if (existe) {
			addMensagemErro("Já foi adicionada uma cláusula para o atributo "+atributoSeletor+".");
			return null;
		}

		if (isAtributoClausula()) {

			Object obj = ReflectionUtil.newInstance(consulta.getClasse());
			Field f = ReflectionUtil.getField(obj.getClass(), atributoSeletor);

			consulta.getClausulas().add(new ClausulaSeletor(f.getName()));
		}

		return null;
	}

	private boolean isAtributoClausula() {
		if (ValidatorUtil.isNotEmpty(consulta.getClasse()) && ValidatorUtil.isNotEmpty(atributoSeletor)) {
			Object obj = ReflectionUtil.newInstance(consulta.getClasse());
			Field f = ReflectionUtil.getField(obj.getClass(), atributoSeletor);

			return f.getType().isPrimitive() || f.getType().isEnum() || f.getType().isInstance(new String());
		}

		return false;
	}

	public List<SelectItem> getAtributos() {

		if (ValidatorUtil.isNotEmpty(consulta.getClasse())) {


			List<Field> lista = getAtributosValidos(consulta.getClasse());

			return ComboBoxUtil.toSelectItens(lista, "name", "name");
		}

		return null;
	}

	private List<Field> getAtributosValidos(String classe) {

		try {
			if (!Modifier.isAbstract(Class.forName(classe).getModifiers())) {
				Object obj = ReflectionUtil.newInstance(classe);
				List<Field> lista = ReflectionUtil.findFieldsWithAnnotation(obj.getClass(), Column.class);

				return lista;

			}
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}

		return new ArrayList<>();
	}

	public String removeClausula() {

		String param = getParameter("clausula");

		for (int i = 0 ; i < consulta.getClausulas().size() ; i++) {
			if (consulta.getClausulas().get(i).getAtributo().equalsIgnoreCase(param)) {
				consulta.getClausulas().remove(i);
				break;
			}
		}

		return null;
	}

	public String getTextoParametros() {

		String retorno = "";
		if (ValidatorUtil.isNotEmpty(consulta.getProjecao())) {
			int i = 1;
			List<String> params = new ArrayList<>();
			String expressaoTemp = "";
			for (ProjecaoSeletor projecao : consulta.getProjecao()) {
				if (projecao.isVlSeletor()) {
					params.add(projecao.getAtributo() +" - $"+i);
					expressaoTemp += " $"+i;
					i++;
				}
			}

			if (ValidatorUtil.isEmpty(consulta.getExpressao()))
				consulta.setExpressao(expressaoTemp.trim());

			retorno = StringUtil.geraStringUnicaSeparadaPorVirgula(params);
		}

		return retorno;
	}

	@Override
	public void carregarDadosListagem() throws Exception {
		seletores = daoListaValorItem.findAllByTipo(TipoDadoItemFormulario.AUTOCOMPLETE, controladorPaginacao.getPaginacao());
	}

	public String compilaSeletor() throws NegocioException {

		valida();

		query = DescritorSeletorHelper.controiConsulta(consulta);
		return null;
	}

	public List<SelectItem> getItensAutocomplete(String paramEntrada) throws InstantiationException,
		IllegalAccessException, ClassNotFoundException, NoSuchFieldException, SecurityException{

		resultado = dao.realizaConsulta(consulta, paramEntrada);

		return DescritorSeletorHelper.constroiAutocomplete(consulta, resultado);
	}

	public String cadastro() throws DAOException, NegocioException {

		valida();

		processador.salvaAutocomplete(obj, consulta);

		ListaMensagemUtil.addMensagemSucesso("Seletor criado com sucesso.");

		return Modulo.getPaginaModulo(Modulo.GESTAO_GERENTE_DTI);
	}

	public String cancela() throws DAOException, NegocioException {

		return Modulo.getPaginaModulo(Modulo.GESTAO_GERENTE_DTI);
	}

	public String ativaDesativaSeletor() throws DAOException, NegocioException {

		if (!isExisteParametro("seletor")) {
			addMensagemErro("Não foi possível identificar o item para ativação/desativação.");
			return null;
		}

		ListaValorItem objBD = getGenericDao().findByPrimaryKey(ListaValorItem.class, getParameterLong("seletor"));
		getGenericDao().detach(objBD);

		String msg = "";
		if (ValidatorUtil.isNotEmpty(objBD.getDataFim()))
			msg = "Seletor ativado com sucesso.";
		else
			msg = "Seletor desativado com sucesso.";

		processador.ativarDesativar(objBD);

		addMensagemInformacao(msg);
		return redirect(LIST);
	}

	private void valida() throws NegocioException {
		validador.validaRegrasNegocio(consulta);
	}

	public String getTipoAtributo(String classe, String atributo) {

		if (ValidatorUtil.isNotEmpty(classe)) {
			Object obj = ReflectionUtil.newInstance(classe);
			Field f = ReflectionUtil.getField(obj.getClass(), atributo);

			return f.getType().getName();
		}

		return null;
	}
	
	public boolean isDesabilitaAlteracao(long idSeletor) {
		ListaValorItem item = new ListaValorItem();
		
		item = daoListaValorItem.findByPrimaryKey(ListaValorItem.class, idSeletor);

		if (item.getClasse().equals(SeletorDinamico.class.getName()))
			return false;
			
		return true;
	}

	public ETipoClausula[] getTiposClausula() {
		return ETipoClausula.values();
	}

	public EOperadorComparacao[] getOperadoresComparacao() {
		return EOperadorComparacao.values();
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public String resultQuery() {
		return query;
	}

	public String getTipoSeletor() {
		return tipoSeletor;
	}

	public void setTipoSeletor(String tipoSeletor) {
		this.tipoSeletor = tipoSeletor;
	}

	public String getAtributoSeletor() {
		return atributoSeletor;
	}

	public void setAtributoSeletor(String atributoSeletor) {
		this.atributoSeletor = atributoSeletor;
	}

	public DescritorSeletor getConsulta() {
		return consulta;
	}

	public void setConsulta(DescritorSeletor consulta) {
		this.consulta = consulta;
	}

	public List<Object[]> getResultado() {
		return resultado;
	}

	public void setResultado(List<Object[]> resultado) {
		this.resultado = resultado;
	}

	public Object getAutocomplete() {
		return autocomplete;
	}

	public void setAutocomplete(Object autocomplete) {
		this.autocomplete = autocomplete;
	}

	public Object getAutocompleteId() {
		return autocompleteId;
	}

	public void setAutocompleteId(Object autocompleteId) {
		this.autocompleteId = autocompleteId;
	}

	public List<ListaValorItem> getSeletores() {
		return seletores;
	}

	public void setSeletores(List<ListaValorItem> seletores) {
		this.seletores = seletores;
	}

	public ListaValorItem getObj() {
		return obj;
	}

	public void setObj(ListaValorItem obj) {
		this.obj = obj;
	}

}
