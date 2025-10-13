package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.PortalPublicoMBean;

/**
 * MBean Base para as consultas públicas do portal público
 * 
 * @author Jusabe Samuel
 *
 */
@Named
public class BaseConsultaPublicaMBean<T> extends PortalPublicoMBean<T>{
	
	/** Calendário base para a realização das consultas */
	protected int ano;

	Date dataInicial, dataFinal;
	
	/** Calendário base para a realização das consultas */
	protected CalendarioEvento calendario;
	
	/** Programa base para a realização das consultas */
	protected Programa programa;
	
	/** Instituição de Ensino base para a realização das consultas */
	protected InstituicaoEnsino instituicaoEnsino;
	
	/** Lista de programas associado a IES selecionada para a realização das consultas */
	protected List<SelectItem> programas;
	
	/** Lista de calendários evento do coleta */
	protected List<SelectItem> calendarios;
	
	/** Indica o calendário vigente */
	protected boolean calendarioVigente;
	
	protected long idAddProgramaIes;
	
	/** Exibe o campo de ano */
	private boolean exibeAno;
	
	/** Exibe o campo de buscar por todas as IES */
	private boolean exibeTodasIes;
	
	/** Exibe a lista de calendários para seleção*/
	private boolean exibeCalendario;
	
	/** Caso seja um programa em rede, essa variável define se a consulta será com todas as 
	 * ies do programa */
	protected boolean buscarTodasIes;
	
	protected Map<Long, Boolean> mapaProgramasRede;
	
	protected boolean primeiraConsulta;
	
	/**
	 * Limpa os dados dos campos base para a consulta pública
	 * @throws Exception 
	 */
	protected void resetCamposBase() throws Exception{
		ano = CalendarUtil.getAnoAtual();
		calendario = new CalendarioEvento();
		programa = new Programa();
		instituicaoEnsino = new InstituicaoEnsino();
		programas = new ArrayList<SelectItem>();
		calendarios = new ArrayList<SelectItem>();
		mapaProgramasRede = new HashMap<Long, Boolean>();
		
		exibeAno = true;
		exibeCalendario = false;
		exibeTodasIes = false;
		
		buscarTodasIes = false;
		preencherComboCalendario();
	}
	
	/**
	 * Método responsável por validar os campos para a listagem
	 * 
	 * @param lista
	 */
	protected void validateCamposBase(ListaMensagens lista) throws DAOException {

        if (exibeAno) {
            ValidatorUtil.validateRequired(ano, "Ano", lista);

            Integer anoBase = ParametroHelper.getInstance().getParametroInt(ParametrosGerais.INICIO_ANO_CONSULTA_PUBLICA);

            if (ano < anoBase) {
                lista.addErro("Ano: Consulta dos dados atualizáveis disponível somente para o quadriênio atual.");
            }

        } else if (exibeCalendario)
            ValidatorUtil.validateRequired(calendario, "Calendário", lista);

        ValidatorUtil.validateRequired(instituicaoEnsino, "Instituição de Ensino Superior", lista);

        if (isProgramaObrigatorio())
            ValidatorUtil.validateRequired(programa, "Programa", lista);

	}
	
	/**
	 * Preenche o combo de calendários evento coleta
	 * 
	 * @throws Exception
	 */
	public void preencherComboCalendario() throws Exception{
		calendarios = toSelectItens(getDao(CalendarioColetaDadosDao.class).findGeral(), "id", "denominacao");
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		executarConsultaProgramas(true);
	}
	
	/**
	 * Método responsável por realizar as consultas referente a programas
	 * 
	 * @throws Exception
	 */
	protected void executarConsultaProgramas(boolean somenteAtivos) throws Exception{
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0){
			List<Programa> lista = getDao(ProgramaDao.class).findProgramsByIES(instituicaoEnsino.getId(), null, somenteAtivos);
			Collections.sort(lista);			
			List<Long> listaProgramasEmRede = new ArrayList<Long>();
			if (!ValidatorUtil.isEmpty(lista))
				listaProgramasEmRede = getDao(ProgramaDao.class).findProgramasRedeByProgramas(lista);
			programas.clear();
			for(Programa prog : lista) {
				prog.setRede(listaProgramasEmRede.contains(prog.getId()));
				mapaProgramasRede.put(prog.getId(), listaProgramasEmRede.contains(prog.getId()));
				SelectItem item = new SelectItem();
				IdiomaMBean idioma = new IdiomaMBean();
				item.setValue(prog.getId());
				if(  prog.isRede() && idioma.isPortugues()) {					
					item.setLabel(prog.getDescricao() + " (Programa em Rede) ");
				} else if( prog.isRede() && idioma.isIngles()) {
					item.setLabel(prog.getDescricaoIngles() + " (Associated Programs) ");
				} else if(idioma.isIngles()) {
					item.setLabel(prog.getDescricaoIngles());
				} else {
					item.setLabel(prog.getDescricao());
				}
				programas.add(item);
			}			
			
		}
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * Responsável por cancelar a consulta
	 * 
	 * @return
	 */
	public String cancelarConsulta(){
		finalizarOperacao();
		return INDEX;
	}
	
	public String cancelarColeta() {
		finalizarConversacao();
		return redirect(redirectInformacoesPrograma()) + "isColeta=true";
	}

	public boolean isProgramaObrigatorio() {
		return true;
	}
	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public List<SelectItem> getCalendarios() {
		return calendarios;
	}

	public void setCalendarios(List<SelectItem> calendarios) {
		this.calendarios = calendarios;
	}

	public boolean isCalendarioVigente() {
		return calendarioVigente;
	}

	public void setCalendarioVigente(boolean calendarioVigente) {
		this.calendarioVigente = calendarioVigente;
	}

	public long getIdAddProgramaIes() {
		return idAddProgramaIes;
	}

	public void setIdAddProgramaIes(long idAddProgramaIes) {
		this.idAddProgramaIes = idAddProgramaIes;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public boolean isExibeAno() {
		return exibeAno;
	}

	public void setExibeAno(boolean exibeAno) {
		this.exibeAno = exibeAno;
	}

	public boolean isExibeTodasIes() {
		return exibeTodasIes;
	}

	public void setExibeTodasIes(boolean exibeTodasIes) {
		this.exibeTodasIes = exibeTodasIes;
	}

	public boolean isBuscarTodasIes() {
		return buscarTodasIes;
	}

	public void setBuscarTodasIes(boolean buscarTodasIes) {
		this.buscarTodasIes = buscarTodasIes;
	}

	public Map<Long, Boolean> getMapaProgramasRede() {
		return mapaProgramasRede;
	}

	public void setMapaProgramasRede(Map<Long, Boolean> mapaProgramasRede) {
		this.mapaProgramasRede = mapaProgramasRede;
	}

	public boolean isExibeCalendario() {
		return exibeCalendario;
	}

	public void setExibeCalendario(boolean exibeCalendario) {
		this.exibeCalendario = exibeCalendario;
	}

	public boolean isPrimeiraConsulta() {
		return primeiraConsulta;
	}

	public void setPrimeiraConsulta(boolean primeiraConsulta) {
		this.primeiraConsulta = primeiraConsulta;
	}
	
}
