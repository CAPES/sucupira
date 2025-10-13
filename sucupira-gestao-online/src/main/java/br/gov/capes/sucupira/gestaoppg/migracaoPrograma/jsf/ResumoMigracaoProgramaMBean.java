package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;

@Named
@ViewScoped
public class ResumoMigracaoProgramaMBean extends SucupiraMBean implements Serializable, TabButtonMBean {

	private static final String FORM = "/gestaoppg/migracaoPrograma/formResumoMigracao";
	
	private ProgramaInstituicaoEnsino programaIesOrigem;
	
	private List<Curso> cursosOrigem;
	
	private Curso cursoOrigem;
	
	private InstituicaoEnsino iesDestino;
	
	private Programa programaDestino;
	
	@Inject
	private ControladorMigracaoProgramaMBean controlador;
	
	public static String getFormulario(){
		return FORM;
	}

	@PostConstruct
	public void inicia(){
		programaIesOrigem = getDao(ProgramaInstituicaoEnsinoDao.class).findByProgramaIntituicaoEnsino(controlador.getObj().getIesOrigem().getId(), 
				controlador.getObj().getProgramaOrigem().getId());
		cursosOrigem = getDao(CursoDao.class).findAtivosByPrograma(controlador.getObj().getProgramaOrigem().getId(), false);
		
		Map<Curso,CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByCurso(SucupiraUtil.getIdsObjetos(cursosOrigem));
		for (Curso c : cursosOrigem){
			if (conceitos.containsKey(c))
				c.setCursoConceito(conceitos.get(c));
		}
		
		iesDestino = getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(controlador.getObj().getIesDestino().getId());
		
		if (controlador.getObj().getTipo() == TipoMigracaoPrograma.DESMEMBRAMENTO)
			cursoOrigem = getDao(CursoDao.class).findById(controlador.getObj().getCursoOrigem().getId());
		else if (controlador.getObj().getTipo() == TipoMigracaoPrograma.FUSAO){
			programaDestino = getDao(ProgramaDao.class).findById(controlador.getObj().getProgramaDestino().getId());
			programaDestino.setCursos(getDao(CursoDao.class).findAtivosByPrograma(programaDestino.getId(), false));
		}
	}
	
	public boolean valida() {
		
		erros = new ListaMensagens();
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
			
		return true;
	}

	public Collection<Curso> getCursosConceito(){
		if (controlador.getObj().getTipo() == TipoMigracaoPrograma.FUSAO)
			return new ArrayList<Curso>(controlador.getObj().getConceitos().values());
		
		return null;
	}
	
	public String iniciaAba() {
		return redirect(FORM);
	}

	public void carregaObj() {
		
	}
	
	public ControladorMigracaoProgramaMBean getControlador() {
		return controlador;
	}
	
	public void setControlador(ControladorMigracaoProgramaMBean controlador) {
		this.controlador = controlador;
	}
	
	public ProgramaInstituicaoEnsino getProgramaIesOrigem() {
		return programaIesOrigem;
	}
	
	public List<Curso> getCursosOrigem() {
		return cursosOrigem;
	}
	
	public InstituicaoEnsino getIesDestino() {
		return iesDestino;
	}
	
	public Curso getCursoOrigem() {
		return cursoOrigem;
	}
	
	public Programa getProgramaDestino() {
		return programaDestino;
	}
}
