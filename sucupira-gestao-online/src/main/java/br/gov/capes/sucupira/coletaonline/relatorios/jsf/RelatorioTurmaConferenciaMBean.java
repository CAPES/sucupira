package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfTurma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência das Turmas
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioTurmaConferenciaMBean")
@SessionScoped
public class RelatorioTurmaConferenciaMBean extends TemplateRelatorioProgramaMBean<Turma>{

	private static final long serialVersionUID = -1346802960318406947L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioTurma";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelTurma";
	
	/** Representa um lista de turmas usadas no relatório */
	private List<Turma> turmas = new ArrayList<Turma>();
	
	/** Representa um mapa de tituação de pessoas físicas */
	private Map<Long, TituloPessoaFisica> mapPessoaTitulo;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfTurma geradorRelatorio;
	
	/**
	 * Método responsável pela consulta usada em relatório
	 * @throws IOException 
	 * @throws InterruptedException 
	 * @throws NegocioException 
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException, ConfiguracaoAmbienteException, IOException, NegocioException, InterruptedException {
		this.programaIes = programaIes;
		
		if (TemplateRelatorioProgramaMBean.HTML == tipoExibicaoRelatorio) {
			return gerarRelatorioHTML(ano, todosProReitor);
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
		
		long idIes = programaIes.getInstituicaoEnsino().getId();
		long idPrograma = todosProReitor && isModuloProReitor() ? 0 : programaIes.getPrograma().getId();
		long quantidade = getDao(TurmaDao.class).findQuantitativoTurma(ano, idIes, idPrograma);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		result = geradorRelatorio.gerarRelatorio(ano, idPrograma, idIes);
	
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}

	private String gerarRelatorioHTML(Integer ano, boolean todosProReitor) {
		
		long idIes = programaIes.getInstituicaoEnsino().getId();
		long idPrograma = todosProReitor && isModuloProReitor() ? 0 : programaIes.getPrograma().getId();
		turmas = getDao(TurmaDao.class).findByProgramaIes(idPrograma, ano, idIes);
		
		if(ValidatorUtil.isEmpty(turmas)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		mapPessoaTitulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoasPrograma(getIdsPessoa(), null);
		
		for (Turma t: turmas){
			for (DocenteTurma dt : t.getDocentesTurma()){
				dt.setTituloPessoaFisica(mapPessoaTitulo.get(dt.getRelacionamento().getPessoa().getId()));				
			}
		}
		
		return RELATORIO;
	}
	
	/**
	 * Retorna os Docentes associados a turma
	 * 
	 * @return
	 */
	private List<Long> getIdsPessoa(){
		List<Long> ids = new ArrayList<Long>();
		for(Turma t : turmas){
			for (DocenteTurma dt : t.getDocentesTurma()){
				ids.add(dt.getPessoa().getId());
			}
		}
		return ids;
	}
	
	/**
	 * Retorna a Intituição de Ensino do Docente 
	 * 
	 * @param dt
	 * @return
	 */
	public String getInstituicaoDocenteTurma (DocenteTurma dt) {
		
		if (dt.getDiscente() != null || dt.getDocente() != null){
			return dt.getRelacionamento().getSuperPapel().getPessoa().getNmPessoa();
		} 
			
		if (dt.getPartExterno() != null && dt.getTituloPessoaFisica() != null){
			return dt.getTituloPessoaFisica().getInstituicaoEnsino().getNmPessoa();
		}
		
		return "";
		
	}
	

	public Map<Long, TituloPessoaFisica> getMapPessoaTitulo() {
		return mapPessoaTitulo;
	}

	public void setMapPessoaTitulo(Map<Long, TituloPessoaFisica> mapPessoaTitulo) {
		this.mapPessoaTitulo = mapPessoaTitulo;
	}

	public List<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<Turma> turmas) {
		this.turmas = turmas;
	}
	
}