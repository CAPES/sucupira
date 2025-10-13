package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaAreaConcentracaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfDisciplina;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência das Disciplinas.
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioDisciplinaConferenciaMBean")
@SessionScoped
public class RelatorioDisciplinaConferenciaMBean extends TemplateRelatorioProgramaMBean<Disciplina>{

	private static final long serialVersionUID = 7189969399385418941L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioDisciplina";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelDisciplina";
	
	/** Representa uma lista de Disciplinas */
	private List<Disciplina> disciplinas = new ArrayList<Disciplina>();
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfDisciplina geradorRelatorio;
	
	/**
	 * Método responsável pela realização de consulta
	 * @throws IOException 
	 * @throws InterruptedException 
	 * @throws NegocioException 
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException, ConfiguracaoAmbienteException, IOException, NegocioException, InterruptedException {
		this.programaIes = programaIes;
		
		if (TemplateRelatorioProgramaMBean.HTML == tipoExibicaoRelatorio) {
			return gerarRelatorioHTML(ano);
		} else if (TemplateRelatorioProgramaMBean.XLS == tipoExibicaoRelatorio) {
			return gerarXls(programaIes, ano, todosProReitor);
		}
		return null;
	}
	
	private String gerarXls(ProgramaInstituicaoEnsino programaIes, Integer ano, boolean todosProReitor) throws IOException, NegocioException, InterruptedException {

		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
				
		arquivo = null;
		erro = false;
		
		long idIes = 0;
		long idPrograma = 0;
		if (todosProReitor && isModuloProReitor())
			idIes = programaIes.getInstituicaoEnsino().getId();
		else 
			idPrograma = programaIes.getPrograma().getId();
		
		long quantidade = getDao(DisciplinaDao.class).findTotalDisciplinas(idPrograma, idIes, ano);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		result = geradorRelatorio.gerarRelatorio(ano, idPrograma, idIes);
	
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}
	
	private String gerarRelatorioHTML(Integer ano) {
		disciplinas = getDao(DisciplinaDao.class).findAllByProgramaIes(0, programaIes.getPrograma().getId(), ano);
		
		if(ValidatorUtil.isEmpty(disciplinas)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		HashMap<Long, List<DisciplinaCurso>> mapDisciplinaCurso = getDao(DisciplinaCursoDao.class).findByDisciplinas(disciplinas);
		HashMap<Long, List<DisciplinaAreaConcentracao>> mapDisciplinaArea = getDao(DisciplinaAreaConcentracaoDao.class).findByDisciplinas(disciplinas);
		
		for(Disciplina d :disciplinas){
			d.setDisciplinasCurso(mapDisciplinaCurso.get(d.getId()));
			d.setDisciplinaAreaConcentracao(mapDisciplinaArea.get(d.getId()));
		}
		
		return RELATORIO;
	}

	public List<Disciplina> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(List<Disciplina> disciplinas) {
		this.disciplinas = disciplinas;
	}
	
}