package br.gov.capes.sucupira.coletaonline;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorFormularioMetadadoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
/**
 * Classe de teste que verifica as regras de négocio aplicadas no caso de uso de 
 * Manutenção de Formulários Dinâmicos. O caso de uso em questão é responsável por
 * manter {@link FormularioMetadadoPrograma}, {@link MetadadosPrograma} e {@link DetalheMetadadoPrograma}.
 * 
 * @author taekob
 *
 */
public class FormularioMetadadosProgramaTest extends AbstractSucupiraTeste{
	
	@InjectMocks
	private ProcessadorFormularioMetadadoPrograma processador;
	
	@Mock
	private FormularioMetadadoProgramaDao dao;
	
	public void inicializaDao() {}
	
	public void inicializaProcessador() {
		processador.setFormDao(dao);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_nulo() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("O formulário não foi preenchido.");
		processador.validateFormulario(null);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_naoPreenchido() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Alguns dados do formulário não foram preenchidos.");
		
		processador.validateFormulario(getFomularioMetadadoPrograma());
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_semMetadado() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("É necessário que haja pelo menos um quesito adicionado ao formulário.");
		
		processador.validateMetadado(getFomularioMetadadoProgramaColeta(1));
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_metadado_naoPreenchido() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Os dados obrigatórios de quesitos não foram preenchidos.");
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColeta(1);
		MetadadosPrograma m = getMetadadoPrograma();
		form.getMetadados().add(m);
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
        	.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateMetadado(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_metadado_semDetalhe() throws NegocioException{
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColeta(1);
		MetadadosPrograma m = getMetadadoProgramaPreenchido(1, 1);
		form.getMetadados().add(m);
		
		exception.expect(NegocioExceptionMatcher.hasCode("É necessário que o quesito "+m.getNmItemPropostaPrograma()+" tenha pelo menos um item associado."));
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
        	.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateMetadado(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_detalheMetadado_naoPreenchido() throws NegocioException{
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColeta(1);
		MetadadosPrograma m = getMetadadoProgramaPreenchido(1, 1);
		m.getDetalhesMetadadoPrograma().add(getDetalheMetadadoPrograma());
		form.getMetadados().add(m);
		
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios de algum(ns) item(ns) do quesito "+m.getNmItemPropostaPrograma()+" não foram preenchidos."));
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
        	.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateMetadado(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoColeta_jaExistente() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Já existe um formulário cadastrado com os mesmo dados.");
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColetaPreenchido(2);
		form.setId(0);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(getListaFormularioMetadadoProgramaColeta());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoColeta_emRede_jaExistente() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Já existe um formulário cadastrado com os mesmo dados.");
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColetaPreenchido(2);
		form.setId(0);
		form.setEmRede(true);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(getListaFormularioMetadadoProgramaColetaEmRede());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoColeta_programaFormacao_jaExistente() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Já existe um formulário cadastrado com os mesmo dados.");
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColetaPreenchido(2);
		form.setId(0);
		form.setModalidade(new ProgramaModalidade(ProgramaModalidade.PROFISSIONAL));
		form.setEmRede(true);
		form.setProgramaFormacao(true);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(getListaFormularioMetadadoProgramaColetaProgramaFormacao());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoCursosNovos_jaExistente() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Já existe um formulário cadastrado com os mesmo dados.");
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaCursosNovos(2);
		form.getMetadados().add(getMetadadoPrograma());
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true,  form.isProgramaFormacao(), null))
			.thenReturn(getListaFormularioMetadadoProgramaCursosNovos());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoAnaliseMerito_jaExistente() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Já existe um formulário cadastrado com os mesmo dados.");
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaAnaliseMerito(2,Evento.ANALISE_MERITO_PCN);
		form.getMetadados().add(getMetadadoPrograma());
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			        .thenReturn(getListaFormularioMetadadoProgramaAnaliseMerito(Evento.ANALISE_MERITO_PCN));
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoCursosNovos_anoBaseInformado() throws NegocioException{
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaCursosNovos(1);
		form.getMetadados().add(getMetadadoPrograma());
		form.setAnoBase(2013);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados com ano base especificado."));
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoAnaliseMerio_anoBaseInformado() throws NegocioException{
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaAnaliseMerito(1, Evento.ANALISE_MERITO_PCN);
		form.getMetadados().add(getMetadadoPrograma());
		form.setAnoBase(2013);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados com ano base especificado."));
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoAnaliseMerio_maisDeUmMetadado() throws NegocioException{
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaAnaliseMerito(1, Evento.ANALISE_MERITO_PCN);
		MetadadosPrograma m1 = getMetadadoProgramaPreenchido(1, 1);
		m1.getDetalhesMetadadoPrograma().add(getDetalheMetadadoProgramaPreenchido(1, 1));
		MetadadosPrograma m2 = getMetadadoProgramaPreenchido(2, 2);
		m2.getDetalhesMetadadoPrograma().add(getDetalheMetadadoProgramaPreenchido(2, 1));
		form.getMetadados().add(m1);
		form.getMetadados().add(m2);
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para evento de ANÁLISE DE MÉRITO não podem ser cadastrados com mais de um quesito."));
		
		processador.validateMetadado(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_metadado_nrOrdemRepetido() throws NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("O formulário possui mais de um quesito com mesmo número de ordem.");
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColetaPreenchido(1);
		form.getMetadados().add(getMetadadoProgramaPreenchido(2, 1));
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
        	.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateMetadado(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_detalheMetadado_nrOrdemRepetido() throws NegocioException{
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColetaPreenchido(1);
		form.getMetadados().iterator().next().getDetalhesMetadadoPrograma().add(getDetalheMetadadoProgramaPreenchido(2, 1));
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
        	.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		exception.expect(NegocioExceptionMatcher.hasCode("O quesito "+form.getMetadados().iterator().next().getNmItemPropostaPrograma()
				+" possui mais de um item com mesmo número de ordem."));
		
		processador.validateMetadado(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_detalheMetadado_nomeRepetido() throws NegocioException{
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColeta(1);
		MetadadosPrograma m = getMetadadoProgramaPreenchido(1, 1);
		DetalheMetadadoPrograma d = getDetalheMetadadoProgramaPreenchido(1, 1);
		DetalheMetadadoPrograma d2 = getDetalheMetadadoProgramaPreenchido(2, 2);
		d2.setNmDetalheMetadadoPrograma(d.getNmDetalheMetadadoPrograma());
		m.getDetalhesMetadadoPrograma().add(d);
		m.getDetalhesMetadadoPrograma().add(d2);
		form.getMetadados().add(m);
		
		exception.expect(NegocioExceptionMatcher.hasCode("Existem itens no quesito "+m.getNmItemPropostaPrograma()+" cadastrado com o mesmo nome."));
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
        	.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateMetadado(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoCursosNovos_comModalidade() throws NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados associados a uma modalidade."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaCursosNovos(1);
		form.getMetadados().add(getMetadadoPrograma());
		form.setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoAnaliseMerito_comModalidade() throws NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados associados a uma modalidade."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaAnaliseMerito(1, Evento.ANALISE_MERITO_PCN);
		form.getMetadados().add(getMetadadoPrograma());
		form.setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			        .thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoCursosNovos_comEmRede() throws NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados para associação com programas EM REDE."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaCursosNovos(1);
		form.getMetadados().add(getMetadadoPrograma());
		form.setEmRede(Boolean.TRUE);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			    .thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoAnaliseMerito_comEmRede() throws NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados para associação com programas EM REDE."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaAnaliseMerito(1, Evento.ANALISE_MERITO_PCN);
		form.getMetadados().add(getMetadadoPrograma());
		form.setEmRede(Boolean.TRUE);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			   .thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoCursosNovos_comProgramaFormacao() throws NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados para associação com programas de formação para professores (PROFS)."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaCursosNovos(1);
		form.getMetadados().add(getMetadadoPrograma());
		form.setProgramaFormacao(Boolean.TRUE);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			    .thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoAnaliseMerito_comProgramaFormacao() throws NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados para associação com programas de formação para professores (PROFS)."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaAnaliseMerito(1, Evento.ANALISE_MERITO_PCN);
		form.getMetadados().add(getMetadadoPrograma());
		form.setProgramaFormacao(Boolean.TRUE);
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			   .thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoColeta_comProgramaFormacao_semEmRede_semModalidadeProfissional() throws NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Formulários para programas de formação para professores (PROFs) só podem ser cadastrados/alterados se forem do evento COLETA DE DADOS, para programas em rede e modalidade PROFISSIONAL."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColetaPreenchido(1);
		form.setEmRede(false);
		form.setProgramaFormacao(true);
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	

	@Test
	public void cadastro_formularioMetadadosPrograma_eventoColeta_comProgramaFormacao_semModalidadeProfissional() throws NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Formulários para programas de formação para professores (PROFs) só podem ser cadastrados/alterados se forem do evento COLETA DE DADOS, para programas em rede e modalidade PROFISSIONAL."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColetaPreenchido(1);
		form.setEmRede(true);
		form.setProgramaFormacao(true);
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	
	@Test
	public void cadastro_formularioMetadadosPrograma_eventoColeta_comProgramaFormacao_semEmRede() throws NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Formulários para programas de formação para professores (PROFs) só podem ser cadastrados/alterados se forem do evento COLETA DE DADOS, para programas em rede e modalidade PROFISSIONAL."));
		
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColetaPreenchido(1);
		form.setModalidade(new ProgramaModalidade(ProgramaModalidade.PROFISSIONAL));
		form.setEmRede(false);
		form.setProgramaFormacao(true);
		
		Mockito.when(processador.getFormDao().findGeral(form.getAnoBase(), form.getEvento().getId(), true, form.getModalidade() != null ? form.getModalidade().getId() : null, 
				true, form.isEmRede(), true, form.isProgramaFormacao(), null))
			.thenReturn(new ArrayList<FormularioMetadadoPrograma>());
		
		processador.validateFormulario(form);
	}
	
	//------------------------------------------------------//
	//														//
	// Métodos de auxilio que criam objetos para os testes	//
	//														//
	//------------------------------------------------------//
	
	private FormularioMetadadoPrograma getFomularioMetadadoPrograma(){
		FormularioMetadadoPrograma form = new FormularioMetadadoPrograma();
		form.init();
		return form;
	}
	
	private MetadadosPrograma getMetadadoPrograma() {
		MetadadosPrograma m = new MetadadosPrograma();
		m.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
		return m;
	}
	
	private DetalheMetadadoPrograma getDetalheMetadadoPrograma() {
		return new DetalheMetadadoPrograma();
	}
	
	private FormularioMetadadoPrograma getFomularioMetadadoProgramaColeta(long id){
		FormularioMetadadoPrograma form = getFomularioMetadadoPrograma();
		form.setId(id);
		form.setNome("Formulário 1");
		form.setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		form.setAnoBase(2013);
		form.getEvento().setId(Evento.COLETA_INFORMACAO);
		
		return form;
	}
	
	private FormularioMetadadoPrograma getFomularioMetadadoProgramaCursosNovos(long id){
		FormularioMetadadoPrograma form = getFomularioMetadadoPrograma();
		form.setId(id);
		form.setNome("Formulário 1");
		form.setAnoBase(FormularioMetadadoPrograma.TODOS_ANOS);
		form.getEvento().setId(Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO);
		
		return form;
	}
	
	private FormularioMetadadoPrograma getFomularioMetadadoProgramaAnaliseMerito(long id, long evento){
		FormularioMetadadoPrograma form = getFomularioMetadadoPrograma();
		form.setId(id);
		form.setNome("Formulário 1");
		form.setAnoBase(FormularioMetadadoPrograma.TODOS_ANOS);
		form.getEvento().setId(evento);
		
		return form;
	}
	
	private DetalheMetadadoPrograma getDetalheMetadadoProgramaPreenchido(long id,long nrOrdem) {
		DetalheMetadadoPrograma detalhe = getDetalheMetadadoPrograma();
		detalhe.setId(id);
		detalhe.setNrOrdemApresentacao(nrOrdem);
		detalhe.setNmDetalheMetadadoPrograma("Detalhe "+nrOrdem+"."+nrOrdem);
		detalhe.setQtCaracteres(1000);
		detalhe.setTipoDado("A");
		detalhe.setDhInicio(new Date());
		return detalhe;
	}
	
	private MetadadosPrograma getMetadadoProgramaPreenchido(long id,long nrOrde) {
		MetadadosPrograma metadado = getMetadadoPrograma();
		metadado.setId(id);
		metadado.setNmItemPropostaPrograma("Metadado "+nrOrde);
		metadado.setNrOrdemApresentacao(nrOrde);
		metadado.setTextoAjuda("Texto ajuda "+nrOrde);
		metadado.setDhInicio(new Date());
		return metadado;
	}
	
	private FormularioMetadadoPrograma getFomularioMetadadoProgramaColetaPreenchido(long id){
		FormularioMetadadoPrograma form = getFomularioMetadadoProgramaColeta(id);
		
		MetadadosPrograma metadado = getMetadadoProgramaPreenchido(id,1);
		DetalheMetadadoPrograma detalhe = getDetalheMetadadoProgramaPreenchido(id,1);
		
		metadado.getDetalhesMetadadoPrograma().add(detalhe);
		form.getMetadados().add(metadado);
		
		return form;
	}
	
	private List<FormularioMetadadoPrograma> getListaFormularioMetadadoProgramaColetaProgramaFormacao(){
		return new ArrayList<FormularioMetadadoPrograma>(){{
			FormularioMetadadoPrograma f = getFomularioMetadadoProgramaColeta(1);
			f.setProgramaFormacao(true);
			f.setModalidade(new ProgramaModalidade(ProgramaModalidade.PROFISSIONAL));
			f.setEmRede(true);
			add(f);
			}};
	}
	
	private List<FormularioMetadadoPrograma> getListaFormularioMetadadoProgramaColetaEmRede(){
		return new ArrayList<FormularioMetadadoPrograma>(){{
			FormularioMetadadoPrograma f = getFomularioMetadadoProgramaColeta(1);
			f.setEmRede(true);
			add(f);
			}};
	}
	
	private List<FormularioMetadadoPrograma> getListaFormularioMetadadoProgramaColeta(){
		return new ArrayList<FormularioMetadadoPrograma>(){{add(getFomularioMetadadoProgramaColeta(1));}};
	}
	
	private List<FormularioMetadadoPrograma> getListaFormularioMetadadoProgramaCursosNovos(){
		return new ArrayList<FormularioMetadadoPrograma>(){{add(getFomularioMetadadoProgramaCursosNovos(1));}};
	}
	
	private List<FormularioMetadadoPrograma> getListaFormularioMetadadoProgramaAnaliseMerito(final long evento){
		return new ArrayList<FormularioMetadadoPrograma>(){{add(getFomularioMetadadoProgramaAnaliseMerito(1,evento));}};
	}
}
