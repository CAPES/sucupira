package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.negocio.MigracaoProgramaValidador;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;

@Named
@ViewScoped
public class MigracaoProgramaMBean extends SucupiraMBean implements Serializable, TabButtonMBean {

	private static final String FORM = "/gestaoppg/migracaoPrograma/formMigracaoPrograma";

	private InstituicaoEnsino iesOrigem;
	
	private Programa programaOrigem;
	
	private Curso cursoOrigem;
	
	private InstituicaoEnsino iesDestino;
	
	private Programa programaDestino;
	
	private Date dataCorte;
	
	private TipoMigracaoPrograma tipo;
	
	private List<TipoMigracaoPrograma> tiposMigracao;
	
	@Inject
	private ControladorMigracaoProgramaMBean controlador;
	
	@Inject
	private MigracaoProgramaValidador validador;
	
	@PostConstruct
	public void inicia() throws Exception{
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getTipo()))
			tipo = controlador.getObj().getTipo();
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getIesOrigem()))
			iesOrigem = controlador.getObj().getIesOrigem();
		else
			iesOrigem = new InstituicaoEnsino();
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getIesDestino()))
			iesDestino = controlador.getObj().getIesDestino();
		else
			iesDestino = new InstituicaoEnsino();
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getProgramaDestino()))
			programaDestino = controlador.getObj().getProgramaDestino();
		else
			programaDestino = new Programa();
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getProgramaOrigem()))
			programaOrigem = controlador.getObj().getProgramaOrigem();
		else
			programaOrigem = new Programa();
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getCursoOrigem()))
			cursoOrigem = controlador.getObj().getCursoOrigem();
		else
			cursoOrigem = new Curso();
		
		tiposMigracao = Arrays.asList(TipoMigracaoPrograma.NOVO_PROGRAMA,TipoMigracaoPrograma.FUSAO);

	}
	
	public static String getFormulario(){
		return FORM;
	}
	
	private void reset() {
		iesOrigem = new InstituicaoEnsino();
		programaOrigem = new Programa();
		cursoOrigem = new Curso();
		
		iesDestino = new InstituicaoEnsino();
		programaDestino = new Programa();
	}

	public void carregaProgramaOrigem(AjaxBehaviorEvent e){
		controlador.getObj().setCursoOrigem(new Curso());
	}
	
	public void carregaProgramaDestino(AjaxBehaviorEvent e){
		controlador.getObj().setProgramaDestino(new Programa());
	}
	
	public void resetaMigracao(AjaxBehaviorEvent e){
		reset();
	}
	
	public List<SelectItem> getProgramasPorIesOrigem(){
		if (ValidatorUtil.isNotEmpty(iesOrigem))
			return toSelectItens(getDao(ProgramaDao.class).findByIES(iesOrigem.getId(), true, true),"id","descricao");
		
		return null;
	}
	
	public List<SelectItem> getProgramasPorIesDestino(){
		if (ValidatorUtil.isNotEmpty(iesDestino))
			return toSelectItens(getDao(ProgramaDao.class).findByIES(iesDestino.getId(), true, true),"id","descricao");
		
		return null;
	}
	
	public List<SelectItem> getCursosPorProgramaOrigem(){
		if (ValidatorUtil.isNotEmpty(programaOrigem))
			return toSelectItens(getDao(CursoDao.class).findAtivosByPrograma(programaOrigem.getId(), true), "id", "descricao");
		
		return null;
	}
	
	public boolean isAlteracao() {
		return ValidatorUtil.isNotEmpty(controlador.getObj());
	}
	
	public List<SelectItem> getTiposMigracao(){
		return toSelectItens(tiposMigracao);
	}

	public InstituicaoEnsino getIesOrigem() {
		return iesOrigem;
	}

	public void setIesOrigem(InstituicaoEnsino iesOrigem) {
		this.iesOrigem = iesOrigem;
	}

	public Programa getProgramaOrigem() {
		return programaOrigem;
	}

	public void setProgramaOrigem(Programa programaOrigem) {
		this.programaOrigem = programaOrigem;
	}

	public Curso getCursoOrigem() {
		return cursoOrigem;
	}

	public void setCursoOrigem(Curso cursoOrigem) {
		this.cursoOrigem = cursoOrigem;
	}

	public InstituicaoEnsino getIesDestino() {
		return iesDestino;
	}

	public void setIesDestino(InstituicaoEnsino iesDestino) {
		this.iesDestino = iesDestino;
	}

	public Programa getProgramaDestino() {
		return programaDestino;
	}

	public void setProgramaDestino(Programa programaDestino) {
		this.programaDestino = programaDestino;
	}

	public Date getDataCorte() {
		return dataCorte;
	}

	public void setDataCorte(Date dataCorte) {
		this.dataCorte = dataCorte;
	}

	public TipoMigracaoPrograma getTipo() {
		return tipo;
	}

	public void setTipo(TipoMigracaoPrograma tipo) {
		this.tipo = tipo;
	}
	
	public boolean valida() {
		
		erros = new ListaMensagens();
		
		erros.addAll(validador.validaInstituicaoEnsinoOrigem(iesOrigem));
		erros.addAll(validador.validaProgramaOrigem(programaOrigem));
		erros.addAll(validador.validaInstituicaoEnsinoDestino(iesDestino));
		erros.addAll(validador.validaTipoMigracao(tipo, iesOrigem, iesDestino, programaOrigem, programaDestino, cursoOrigem));
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
			
		return true;
	}

	public String iniciaAba() {
		return redirect(FORM);
	}

	public void carregaObj() {
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getTipo()) && !controlador.getObj().getTipo().equals(tipo)){
			controlador.resetDadosGerais();
			controlador.resetListas();
		} else if (ValidatorUtil.isNotEmpty(controlador.getObj().getProgramaOrigem()) && !controlador.getObj().getProgramaOrigem().equals(programaOrigem)){
			controlador.getObj().setDataReferencia(null);
			controlador.resetListas();
		}
		
		controlador.getObj().setProgramaOrigem(programaOrigem);
		controlador.getObj().setIesOrigem(iesOrigem);
		controlador.getObj().setIesDestino(iesDestino);
		controlador.getObj().setProgramaDestino(programaDestino);
		controlador.getObj().setCursoOrigem(cursoOrigem);
		controlador.getObj().setTipo(tipo);
		
	}
	
	public ControladorMigracaoProgramaMBean getControlador() {
		return controlador;
	}
	
	public void setControlador(ControladorMigracaoProgramaMBean controlador) {
		this.controlador = controlador;
	}
}