package br.gov.capes.sucupira.coletaonline.validador;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang.RandomStringUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;

public class FormularioProducaoValidadorTest extends AbstractSucupiraTeste {

	@InjectMocks
	FormularioProducaoValidador validador;
	
	@Mock
	GenericDao genericDao;
	
	@Mock
	FormularioProducaoDao dao;
	
	@Override
	public void inicializaProcessador() {

	}

	@Override
	public void inicializaDao() {
		
		FormularioProducao formulario = getFormulario();
		
		List<ItemFormularioProducao> itens = new ArrayList<>();
		itens.add(getItemFormulario(formulario, 1));
		itens.add(getItemFormulario(formulario, 2));
		
		Mockito.when(genericDao.findByFields(ItemFormularioProducao.class, new String[] {"formulario.id","ativo"}, new Object[] {formulario.getId(),Boolean.TRUE}))
			.thenReturn(itens);
		
		Mockito.when(dao.existeFormularioProducaoAreas(formulario.getSubtipo().getId(), formulario.getTipo().getId(), formulario.getId(), formulario.getAnoReferencia(), formulario.getAreas())).thenReturn(false);
	}

	private ItemFormularioProducao getItemFormulario(FormularioProducao formulario, long nrOrdem) {
		ItemFormularioProducao item = new ItemFormularioProducao();
		item.setId(nrOrdem);
		item.setLabel("ITEM_"+nrOrdem);
		item.setNumeroOrdem(nrOrdem);
		item.getFormulario().setId(formulario.getId());
		item.getTipoDado().setId(TipoDadoItemFormulario.NUMERICO);
		item.setQtCaracter(100);
		return item;
	}

	private FormularioProducao getFormulario() {
		FormularioProducao formulario = new FormularioProducao();
		formulario.setId(1);
		formulario.setAnoReferencia(2019);
		formulario.setNome("FORMULARIO");
		formulario.setDataInicio(CalendarUtil.criarData("01/01/2018"));
		formulario.setTipo(new TipoProducao(TipoProducao.ARTISTICA));
		formulario.setSubtipo(new SubtipoProducao(SubtipoProducao.ARTES_VISUAIS));
		return formulario;
	}

	@Test
	public void validate_formularioNulo_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioFormulario.MSG001.toString());
		validador.valida(null);
	}
	
	@Test
	public void validate_tituloDoFormularioNaoPreenchido_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioFormulario.MSG002.toString());
		
		FormularioProducao formulario = getFormulario();
		formulario.setNome(null);
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_tipoDeProducaoNaoPreenchido_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioFormulario.MSG002.toString());
		
		FormularioProducao formulario = getFormulario();
		formulario.setTipo(new TipoProducao());
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_subtipoDeProducaoNaoPreenchido_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioFormulario.MSG002.toString());
		
		FormularioProducao formulario = getFormulario();
		formulario.setSubtipo(new SubtipoProducao());
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_tituloDoFormularioComMaisDe255Caracteres_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioFormulario.MSG003.toString());
		
		FormularioProducao formulario = getFormulario();
		formulario.setNome(RandomStringUtils.randomAlphabetic(300));
		
		System.out.println("Título submetido: "+formulario.getNome());
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_formularioSemItens_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioFormulario.MSG004.toString());
		
		FormularioProducao formulario = getFormulario();
		formulario.setItens(null);

		validador.valida(formulario);
	}
	
	@Test
	public void validate_formularioDeTipoESubtipoJaExistente_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioFormulario.MSG005.toString());
		
		FormularioProducao formulario = getFormulario();
		formulario.getItens().add(getItemFormulario(formulario, 1));
		
		Mockito.when(dao.existeFormularioProducaoAreas(formulario.getSubtipo().getId(), formulario.getTipo().getId(), formulario.getId(), formulario.getAnoReferencia(), formulario.getAreas())).thenReturn(true);
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioLabelNaoPreenchido_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG001.toString());
		
		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item = getItemFormulario(formulario, 1);
		item.setLabel(null);
		formulario.getItens().add(item);
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioTipoDadoNaoPreenchido_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG001.toString());
		
		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item = getItemFormulario(formulario, 1);
		item.setTipoDado(null);
		formulario.getItens().add(item);
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioQuantidadeCaracterZero_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG001.toString());
		
		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item = getItemFormulario(formulario, 1);
		item.setQtCaracter(0);
		formulario.getItens().add(item);
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioTipoDadoComboSemSeletor_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG001.toString());
		
		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item = getItemFormulario(formulario, 1);
		item.setTipoDado(new TipoDadoItemFormulario());
		item.getTipoDado().setId(TipoDadoItemFormulario.COMBO);
		item.setListaValor(null);
		formulario.getItens().add(item);
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioTipoDadoAutocompleteSemSeletor_lancaNegocioExcecao() throws NegocioException {
		lancaNegocioException(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG001.toString());
		
		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item = getItemFormulario(formulario, 1);
		item.setTipoDado(new TipoDadoItemFormulario());
		item.getTipoDado().setId(TipoDadoItemFormulario.AUTOCOMPLETE);
		item.setListaValor(null);
		formulario.getItens().add(item);
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioValorCampoLabelMaiorQue80_lancaNegocioExcecao() throws NegocioException {
		String label = RandomStringUtils.randomAlphabetic(100);
		
		lancaNegocioException(String.format(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG002.toString(),label));
		
		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item = getItemFormulario(formulario, 1);
		item.setLabel(label);
		formulario.getItens().add(item);
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioValorCampoTextoAjudaMaiorQue1000_lancaNegocioExcecao() throws NegocioException {
		String textoAjuda = RandomStringUtils.randomAlphabetic(1100);
		
		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item = getItemFormulario(formulario, 1);
		item.setTextoAjuda(textoAjuda);
		formulario.getItens().add(item);
		
		lancaNegocioException(String.format(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG003.toString(),item.getLabel()));
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioValorCampoMascaraMaiorQue100_lancaNegocioExcecao() throws NegocioException {
		String mascara = RandomStringUtils.randomAlphabetic(110);
		
		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item = getItemFormulario(formulario, 1);
		item.setMascara(mascara);
		formulario.getItens().add(item);
		
		lancaNegocioException(String.format(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG004.toString(),item.getLabel()));
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioNumeroOrdemZero_lancaNegocioExcecao() throws NegocioException {

		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item1 = getItemFormulario(formulario, 1);
		ItemFormularioProducao item2 = getItemFormulario(formulario, 0);
		formulario.getItens().add(item1);
		formulario.getItens().add(item2);
		
		lancaNegocioException(String.format(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG008.toString(),item2.getLabel()));
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioNumeroOrdemRepetidos_lancaNegocioExcecao() throws NegocioException {

		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item1 = getItemFormulario(formulario, 1);
		ItemFormularioProducao item2 = getItemFormulario(formulario, 2);
		item2.setNumeroOrdem(1);
		formulario.getItens().add(item1);
		formulario.getItens().add(item2);
		
		lancaNegocioException(String.format(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG005.toString(),item1.getLabel(),item2.getLabel()));
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioValorCampoLabelRepetidos_lancaNegocioExcecao() throws NegocioException {

		FormularioProducao formulario = getFormulario();
		
		ItemFormularioProducao item1 = getItemFormulario(formulario, 1);
		ItemFormularioProducao item2 = getItemFormulario(formulario, 2);
		item2.setLabel(item1.getLabel());
		formulario.getItens().add(item1);
		formulario.getItens().add(item2);
		
		lancaNegocioException(String.format(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG006.toString(),item1.getNumeroOrdem(),item2.getNumeroOrdem()));
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_itemFormularioAlteracaoQuantidadeCaracterMenorQueAtual_lancaNegocioExcecao() throws NegocioException {

		FormularioProducao formulario = getFormulario();
		ItemFormularioProducao item1 = getItemFormulario(formulario, 1);
		formulario.getItens().add(item1);
		
		ItemFormularioProducao item = new ItemFormularioProducao();
		item.setId(item1.getId());
		
		ValorItemFormularioProducao valor = new ValorItemFormularioProducao();
		valor.setId(1);
		
		Mockito.when(dao.isItemDeFormularioDeProducaoUtilizado(item.getId())).thenReturn(true);
		
		ItemFormularioProducao itemOriginal = getItemFormulario(formulario, 1);
		itemOriginal.setQtCaracter(itemOriginal.getQtCaracter()+1);
		
		Mockito.when(genericDao.findByFields(ItemFormularioProducao.class, new String[] {"formulario.id","ativo"}, new Object[] {formulario.getId(),Boolean.TRUE}))
			.thenReturn(Arrays.asList(itemOriginal));
		
		lancaNegocioException(String.format(FormularioProducaoValidador.MensagemNegocioItemFormulario.MSG007.toString(),item1.getLabel(),itemOriginal.getQtCaracter()));
		
		validador.valida(formulario);
	}
	
	@Test
	public void validate_criaNovoFormulario() throws NegocioException {

		FormularioProducao formulario = getFormulario();
		formulario.setId(0);
		ItemFormularioProducao item1 = getItemFormulario(formulario, 1);
		item1.setId(0);
		formulario.getItens().add(item1);
		
		Mockito.when(genericDao.findByFields(ItemFormularioProducao.class, new String[] {"formulario.id","ativo"}, new Object[] {formulario.getId(),Boolean.TRUE}))
			.thenReturn(null);
		
		validador.valida(formulario);
		
		Assert.assertTrue(true);
	}
	
	@Test
	public void validate_adicionaNovoItemEmFormularioExistente() throws NegocioException {

		FormularioProducao formulario = getFormulario();
		ItemFormularioProducao item1 = getItemFormulario(formulario, 1);
		ItemFormularioProducao item2 = getItemFormulario(formulario, 2);
		item2.setId(0);
		formulario.getItens().add(item1);
		formulario.getItens().add(item2);
		
		validador.valida(formulario);
		
		Assert.assertTrue(true);
	}
	
	@Test
	public void validate_alteraValorCampoLabelEmItemExistente() throws NegocioException {

		FormularioProducao formulario = getFormulario();
		ItemFormularioProducao item1 = getItemFormulario(formulario, 1);
		item1.setLabel(RandomStringUtils.randomAlphabetic(80));
		formulario.getItens().add(item1);
		
		validador.valida(formulario);
		
		Assert.assertTrue(true);
	}
	
	@Test
	public void validate_aumentaValorCampoQuantidadeCaracterEmItemExistente() throws NegocioException {

		FormularioProducao formulario = getFormulario();
		ItemFormularioProducao item1 = getItemFormulario(formulario, 1);
		item1.setQtCaracter(item1.getQtCaracter()+100);
		formulario.getItens().add(item1);
		
		validador.valida(formulario);
		
		Assert.assertTrue(true);
	}
}
