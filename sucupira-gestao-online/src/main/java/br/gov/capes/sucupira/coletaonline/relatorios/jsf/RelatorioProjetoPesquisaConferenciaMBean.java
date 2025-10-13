package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfProjetoPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência dos Projetos de Pesquisa
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioProjetoPesquisaConferenciaMBean")
@SessionScoped
public class RelatorioProjetoPesquisaConferenciaMBean extends TemplateRelatorioProgramaMBean<ProjetoPesquisa>{

	private static final long serialVersionUID = 2087349082198281710L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioProjetoPesquisa";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelProjetoPesquisa";
	
	/** Representa uma lis de projetos de pesquisa */
	private List<ProjetoPesquisa> projetosPesquisa;
	
	/** Id da linha de pesquisa quando o projeto de pesquisa filtrar pela linha de pesquisa */
	private long idLinhaPesquisa;
	
	/** Tipo de Relatório */
	private Integer tipoRelatorioXLS;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfProjetoPesquisa geradorRelatorio;
	
	private static final Integer TIPO_RELATORIO_XLS_SIMPLES = 1;
	private static final Integer TIPO_RELATORIO_XLS_COM_MEMBROS = 2;
	private static final Integer TIPO_RELATORIO_XLS_COM_FINANCIADORES = 3;
	
	/**
	 * Método responsavel pela geração de relatório de conferência 
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws Exception{
		this.programaIes = programaIes;
		
		if (TemplateRelatorioProgramaMBean.HTML == tipoExibicaoRelatorio) {
			return gerarRelatorioHTML(programaIes, ano);
		} else if (TemplateRelatorioProgramaMBean.XLS == tipoExibicaoRelatorio) 
			return gerarXls(programaIes, ano, todosProReitor);
		
		return null;
	}

	private String gerarRelatorioHTML(ProgramaInstituicaoEnsino programaIes, Integer ano)
			throws IOException, SQLException, DAOException {
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByLinhaArea(ano.intValue(), idLinhaPesquisa, 0, programaIes.getPrograma().getId());
		
		if(ValidatorUtil.isEmpty(projetosPesquisa)) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		List<Long> idsProjeto = SucupiraUtil.getIdsObjetos(projetosPesquisa);
		HashMap<Long, String> mapDescricao = getDao(ProjetoPesquisaDao.class).findDescricao(idsProjeto);
		HashMap<Long, List<MembroProjeto>> mapMembros = getDao(MembroProjetoDao.class).findMembros(idsProjeto, ano.intValue());
		HashMap<Long, List<FinanciadorProjeto>> mapFinanciadores = getDao(FinanciadorProjetoDao.class).findByProjeto(idsProjeto);
		HashMap<ProjetoPesquisa, List<Producao>> mapaProjetoProducao = getDao(ProducaoDao.class).findByProjetoPesquisa(idsProjeto, ano.intValue());
		HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapaProjetoLinha = getDao(ProjetoLinhaPesquisaDao.class).findByProjetoPesquisaAno(idsProjeto, ano.intValue());
		
		for(ProjetoPesquisa proj: projetosPesquisa){
			proj.setDescricao(mapDescricao.get(proj.getId()));
			proj.setMembros(mapMembros.get(proj.getId()));
			proj.setFinanciadores(mapFinanciadores.get(proj.getId()));
			proj.setProducoesAssociadas(mapaProjetoProducao.get(proj));
			ProjetoLinhaPesquisa projetoLinhaPesquisa = mapaProjetoLinha.get(proj);
			if(projetoLinhaPesquisa != null){
				proj.setLinhaPesquisa(projetoLinhaPesquisa.getLinhaPesquisa());
			}
		}
		
		return RELATORIO;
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
		
		long quantidade = getDao(ProjetoPesquisaDao.class).findQuantitativoProjetoPesquisa(ano, idIes, idPrograma, idLinhaPesquisa);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if (TIPO_RELATORIO_XLS_SIMPLES == getTipoRelatorioXLS()) {
			result = geradorRelatorio.gerarRelatorioSimples(ano, idPrograma, idIes, idLinhaPesquisa);
		} else if (TIPO_RELATORIO_XLS_COM_MEMBROS == getTipoRelatorioXLS()) {
			result = geradorRelatorio.gerarRelatorioComMembros(ano, idPrograma, idIes, idLinhaPesquisa);
		} else if (TIPO_RELATORIO_XLS_COM_FINANCIADORES == getTipoRelatorioXLS()) {
			result = geradorRelatorio.gerarRelatorioComFinanciadores(ano, idPrograma, idIes, idLinhaPesquisa);
		}
		
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}
	
	public List<ProjetoPesquisa> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public long getIdLinhaPesquisa() {
		return idLinhaPesquisa;
	}

	public void setIdLinhaPesquisa(long idLinhaPesquisa) {
		this.idLinhaPesquisa = idLinhaPesquisa;
	}
	
	public Integer getTipoRelatorioXLS() {
		if (tipoRelatorioXLS == null) {
			tipoRelatorioXLS = 1;
		}
		return tipoRelatorioXLS;
	}

	public void setTipoRelatorioXLS(Integer tipoRelatorioXLS) {
		this.tipoRelatorioXLS = tipoRelatorioXLS;
	}
}
