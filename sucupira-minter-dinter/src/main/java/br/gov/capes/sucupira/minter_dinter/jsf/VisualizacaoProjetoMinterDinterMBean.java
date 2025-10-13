package br.gov.capes.sucupira.minter_dinter.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorRelatorioProjetoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProjetoMinterDinterHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

@Named
@ViewScoped
public class VisualizacaoProjetoMinterDinterMBean extends SucupiraMBean<PropostaMinterDinter> {

	@Inject
	private ProjetoMinterDinterHelper helper;
	
	@Inject
	private PropostaMinterDinterDao dao;
	
	@EJB
	private ProcessadorRelatorioProjetoMinterDinter gerador;
	
	/** Representa uma lista de arquivos */
	private Future<SucupiraTempFile> result;

	/** Representa um arquivo */
	private SucupiraTempFile arquivo;
	
	/** Indica se o ocorreu erro na geração do relatório */
	private boolean erroRelatorio;
	
	private boolean exibirProcessoRelatorio;
	
	private boolean exibirProjetoAprovadoAntigo;
	
	private String descricaoExecucao;
	
	/**
	 * Responsável por visualizar uma proposta
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 * 
	 * @throws Exception
	 */
	public void visualizar() throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{

		long idProposta = getParameterLong("idProposta");
		getGenericDao().checkExitencia(PropostaMinterDinter.class, idProposta);
		recuperarDadosProposta(idProposta);

	}
	
	/**
	 * Método responsável pela geração de relatório
	 * 
	 * @param projeto
	 * @param publico
	 * @return
	 * @throws IOException 
	 * @throws SQLException 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void gerarRelatorio() throws DAOException, SQLException, IOException, NegocioException {
		
		if(result != null && !result.isDone()){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return;
		}
		
		long idProposta = getParameterLong("proposta");
		getGenericDao().checkExitencia(PropostaMinterDinter.class, idProposta);

		arquivo = null;
		erroRelatorio = false;
		exibirProcessoRelatorio = true;
		
		result = gerador.gerarRelatorio(new PropostaMinterDinter(idProposta));
	}
	
	/**
	 * Método responsável pelo download de arquivo
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload(){

		getCurrentResponse().setContentType("application/pdf");

		OutputStream out;
		try {
			out = getCurrentResponse().getOutputStream();
			byte[] buf = new byte[8192];
			
			InputStream is = new FileInputStream(arquivo);
			
			int c = 0;
			
			while ((c = is.read(buf, 0, buf.length)) > 0) {
				out.write(buf, 0, c);
				out.flush();
			}
			
			is.close();
			
			String nome = "projeto_minter_dinter";
			
			if (obj != null)
				nome += "_"+ obj.getNumeroProposta()+"_"+obj.getAnoProposta();
			
			getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nome + ".pdf\""); 
			
			getFacesContext().responseComplete();
		} catch (IOException e) {
			erroRelatorio = true;
			e.printStackTrace();
		} finally {
			arquivo.delete();
		}

		return null;
	}
	
	/**
	 * Indica a realização do relatório
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;
					
		if(result != null && result.isDone()){
			
			try {
				arquivo =  result.get();
			} catch (Exception e) {
				erroRelatorio = true;
				result = null;
				throw new Exception(e);
			} 
			
			erroRelatorio = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}
	
	/**
	 * Método responsável na recuperação de dados de proposta Minter/Dinter
	 * 
	 * @param proposta
	 * @return
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	private void recuperarDadosProposta(long proposta) throws DAOException{
		obj = new PropostaMinterDinter();
		if (dao.isProjetoAntigoByPropostaMinterDinter(proposta)){
			obj = dao.findProjetadaById(proposta);
			obj.setHistorico(getDao(PropostaSituacaoMinterDinterDao.class).findHistoricoByProjeto(proposta));
			obj.setDocumentos(getGenericDao().findByField(DocumentoMinterDinter.class, "proposta.id", proposta));
			obj.setArquivosReconsideracao(dao.findArquivosReconsideracaoByProjeto(proposta));
		} else {
			obj = helper.carregarDadosProjeto(proposta);
			obj.setDocumentos(helper.carregarDocumentosProjeto(proposta));
			obj.setHistorico(helper.carregarHistoricoProjeto(proposta));
			this.verficarProjetoAprovadoAntigo(obj.getProjetosAntigosPromotor());
		}
	}
	
	public boolean verficarProjetoAprovadoAntigo(List<ProjetoMinterDinterAntigo> projetosAntigosPromotor){
		
		for (ProjetoMinterDinterAntigo projetoMinterDinterAntigo : projetosAntigosPromotor) {
			exibirProjetoAprovadoAntigo = projetoMinterDinterAntigo.isProjetoAprovado();
			descricaoExecucao	= projetoMinterDinterAntigo.getDescricaoExecucao();
		}
		
		return exibirProjetoAprovadoAntigo;
	}
	
	/**
	 * 21/11/24 - Redmine 66148 - Visualizar dados do projeto. Discentes.
	 * 
	 * */
	public void visualizarExecucaoProjeto(PropostaMinterDinter proposta) throws DAOException {
		
		recuperarDadosProposta(proposta.getId());
		for (ProjetoMinterDinterAntigo projetoMinterDinterAntigo : proposta.getProjetosAntigosPromotor()) {
			descricaoExecucao = projetoMinterDinterAntigo.getDescricaoExecucao();
		}
	}
	/**
	 * Método responsável pela exibição de histórico
	 * 
	 * @return
	 */
	public boolean exibirHistorico(){
		return (getUsuarioLogado() != null && (getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) || (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA)));
	}
	
	public String getTituloConceito(){
		if (obj.getTipo().isTipoMestrado())
			return "Conceito do Curso de Mestrado no Programa Promotor:";
		else if (obj.getTipo().isTipoDoutorado())
			return "Conceito do Curso de Doutorado no Programa Promotor:";
		return "Conceito do Curso:";
	}
	
	public String getConceitoCurso(){
		for (Curso c : obj.getPrograma().getCursos()){
			if (obj.getTipo().isTipoMestrado()){
				return c.getCsConceito();
			}else if (obj.getTipo().isTipoDoutorado()){ 
				return c.getCsConceito();
			}
		}
		return null;
	}
	
	public String getDataRecomendacao(){
		return StringUtil.formataData(getDao(ProgramaDao.class).findDataRecomendacao(obj.getPrograma().getId()));
	}
	
	public String getAnoInicioPrograma(){
		Date inicioFuncionamento = getDao(ProgramaDao.class).findDataInicioFuncionamento(obj.getPrograma().getId());
		if (inicioFuncionamento != null)
			return CalendarUtil.getAno(inicioFuncionamento).toString();
		
		return null;
	}

	public boolean isErroRelatorio() {
		return erroRelatorio;
	}

	public void setErroRelatorio(boolean erroRelatorio) {
		this.erroRelatorio = erroRelatorio;
	}

	public boolean isExibirProcessoRelatorio() {
		return exibirProcessoRelatorio;
	}

	public void setExibirProcessoRelatorio(boolean exibirProcessoRelatorio) {
		this.exibirProcessoRelatorio = exibirProcessoRelatorio;
	}

	public boolean isExibirProjetoAprovadoAntigo() {
		return exibirProjetoAprovadoAntigo;
	}

	public void setExibirProjetoAprovadoAntigo(boolean exibirProjetoAprovadoAntigo) {
		this.exibirProjetoAprovadoAntigo = exibirProjetoAprovadoAntigo;
	}

	public String getDescricaoExecucao() {
		return descricaoExecucao;
	}

	public void setDescricaoExecucao(String descricaoExecucao) {
		this.descricaoExecucao = descricaoExecucao;
	}
	
	
}
