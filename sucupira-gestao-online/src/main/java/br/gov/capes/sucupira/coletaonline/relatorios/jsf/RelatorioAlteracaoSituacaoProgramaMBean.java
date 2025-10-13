package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar as operações que envolvem o relatório de alteração da 
 * situação do programa/curso
 * 
 * @author Anelisa Diógenes 
 */

@Named
@SessionScoped
public class RelatorioAlteracaoSituacaoProgramaMBean extends SucupiraMBean<RelatorioAlteracaoSituacaoProgramaMBean>{
	
	public final static String TRANSACAO = "gestaoppg.relatorio.alteracaoSituacaoPrograma";
	public final static String FORM = "/coleta_online/relatorios/relatorioAlteracaoSituacaoPrograma/formRelatorioAlteracaoSituacao";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioAlteracaoSituacaoPrograma/relatorioAlteracaoSituacao";
	
	private boolean checkCurso, checkInstituicao, checkPrograma;
	
	/** Indica o período inicial e final do relatório */
	private Date dataInicial, dataFinal;
	
	/** Representa um mapa com a alteração de situação de um programa associado a 
	 * Intituição de Ensino */
	private Map<InstituicaoEnsino, ArrayList<Programa>> iesProgramaAlteracaoSituacao;
	
	/** Representa uma Intituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/**
	 * Incializa os objetos
	 */
	public void reset(){
		checkCurso = false;
		checkInstituicao = false;
		checkPrograma = false;
		
		dataFinal = null;
		dataInicial = null;
		
		iesProgramaAlteracaoSituacao = new HashMap<InstituicaoEnsino, ArrayList<Programa>>();
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		
		tipoExibicaoRelatorio = "html";
	}
	
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		return redirect(FORM);
	}
	
	/**
	 * Realiza a consulta para ser usada no relatório
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String consultar() throws Exception{
		checkTransacao(TRANSACAO);
		
		if(!valitate())
			return null;
		
		long idInstConsulta = 0;
		long idProgConsulta = 0;
		Date dataInicialConsulta = null;
		Date dataFimConsulta = null;
		dataInicialConsulta = dataInicial;
		dataFimConsulta = dataFinal;
		
		if(checkInstituicao)
			idInstConsulta = instituicaoEnsino.getId();
		
		if(checkPrograma)
			idProgConsulta = programa.getId();
		
		iesProgramaAlteracaoSituacao = new HashMap<InstituicaoEnsino, ArrayList<Programa>>();
		
		if(checkCurso){
			iesProgramaAlteracaoSituacao = getDao(CursoDao.class).getCursoAlteracaoSituacao(idInstConsulta, idProgConsulta, dataInicialConsulta, dataFimConsulta);
		}else{
			iesProgramaAlteracaoSituacao = getDao(ProgramaDao.class).getProgramaAlteracaoSituacao(idInstConsulta, idProgConsulta, dataInicialConsulta, dataFimConsulta);
		}
		
		if(ValidatorUtil.isEmpty(iesProgramaAlteracaoSituacao)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(getTipoExibicaoRelatorio().equals("xls"))
			return gerarXLS();

		return RELATORIO;
	}
	
	private String gerarXLS() throws Exception{
		List<String[]> linhas = new ArrayList<String[]>();
		
		if(checkCurso)
			linhas.add(new String[]{"Instituição de Ensino", "Sigla da Instituiçao de Ensino", "Nome do Programa", "Código do Programa", "Situação Atual do Programa", "Curso", "Nível", "Situação do Curso", "Data da Alteração da Situação", "Data da Desativação"});
		else
			linhas.add(new String[]{"Instituição de Ensino", "Sigla da Instituiçao de Ensino", "Nome do Programa", "Código do Programa", "Situação", "Data da Alteração da Situação", "Data da Homologação da Desativação", "Data da Desativação"});
		Set<InstituicaoEnsino> instituicoes = iesProgramaAlteracaoSituacao.keySet();
		
		for(InstituicaoEnsino ies: instituicoes){
			
			String nomeIes = ies.getNmPessoa();
			String sgIes = ies.getSgInstituicaoEnsino();
			
			String nomePrograma = "";
			String codigoPrograma = "";
			String situacaoAtualProg = "";
			String nomeSituacao = "";
			String nomeCurso = "";
			String nomeNivel = "";
			String nomeSitCurso = "";
			String dataAltCurso = "";
			String dataDesCurso = "";
			String dataDesPrograma = "-";
			String dataHomologaDesPrograma = "-";

			List<Programa> programas = iesProgramaAlteracaoSituacao.get(ies);
			
			for (Programa p: programas){
				
				nomePrograma = p.getNome();
				codigoPrograma = p.getCodigo();

				if (ValidatorUtil.isEmpty(p.getCursos())) {
					for(SituacaoPrograma sp: p.getSituacoesPrograma()) {
					
						nomeSituacao = sp.getTipoSituacao().getDenominacao();

						if(ValidatorUtil.isNotEmpty(sp.getDataDesativacao()) && sp.getTipoSituacao().isDesativado()) {
							dataDesPrograma = CalendarUtil.format(sp.getDataDesativacao(), "dd/MM/yyyy");
						}else
							dataDesPrograma = "-";
						if(ValidatorUtil.isNotEmpty(sp.getDataHomologaDesativacaoCapes()) && sp.getTipoSituacao().isDesativado() ) {
							dataHomologaDesPrograma = CalendarUtil.format(sp.getDataHomologaDesativacaoCapes(), "dd/MM/yyyy");
						}else
							dataHomologaDesPrograma = "-";
						
						linhas.add(new String[]{nomeIes, sgIes, nomePrograma, codigoPrograma, nomeSituacao, CalendarUtil.format(sp.getDataAlteracaoSituacao(), "dd/MM/yyyy"),dataHomologaDesPrograma, dataDesPrograma});
					}
					
				}else{
					situacaoAtualProg = p.getSituacaoPrograma().getTipoSituacao().getDenominacao();
					
					for(Curso c: p.getCursos()){
						nomeCurso = c.getNome();
						nomeNivel = c.getGrauAcademico().getDenominacao();

						for(SituacaoCurso sc: c.getSituacoesCurso()){
							nomeSitCurso =  sc.getTipoSituacao().getDenominacao();
							dataAltCurso = CalendarUtil.format(sc.getDataAlteracaoSituacao(), "dd/MM/yyyy");

							if(ValidatorUtil.isNotEmpty(p.getSituacaoPrograma().getDataDesativacao())) {
								dataDesCurso = CalendarUtil.format(p.getSituacaoPrograma().getDataDesativacao(), "dd/MM/yyyy");
							}else
								dataDesCurso = "-";
							if(ValidatorUtil.isNotEmpty(p.getSituacaoPrograma().getDataHomologaDesativacaoCapes())) {
								dataHomologaDesPrograma = CalendarUtil.format(p.getSituacaoPrograma().getDataHomologaDesativacaoCapes(), "dd/MM/yyyy");
							}else
								dataHomologaDesPrograma = "-";


							linhas.add(new String[]{nomeIes, sgIes, nomePrograma, codigoPrograma, situacaoAtualProg, nomeCurso, nomeNivel, nomeSitCurso, dataAltCurso, dataHomologaDesPrograma, dataDesCurso});
						}
					}
				}
			}
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean valitate() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);

		ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista);
		ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método utilizado por retornar a listagem de Programas associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkTransacao(TRANSACAO);
		
		checkInstituicao = true;
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public Map<InstituicaoEnsino, ArrayList<Programa>> getIesProgramaAlteracaoSituacao() {
		return iesProgramaAlteracaoSituacao;
	}

	public void setIesProgramaAlteracaoSituacao(Map<InstituicaoEnsino, ArrayList<Programa>> iesProgramaAlteracaoSituacao) {
		this.iesProgramaAlteracaoSituacao = iesProgramaAlteracaoSituacao;
	}

	public boolean isCheckCurso() {
		return checkCurso;
	}

	public void setCheckCurso(boolean checkCurso) {
		this.checkCurso = checkCurso;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
}
