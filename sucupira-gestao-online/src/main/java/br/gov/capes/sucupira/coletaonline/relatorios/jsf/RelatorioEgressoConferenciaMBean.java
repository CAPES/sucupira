package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfEgresso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência dos Egressos
 * 
 * @author Rafael Amorim
 *
 */
@Named("relatorioEgressoConferenciaMBean")
@SessionScoped
public class RelatorioEgressoConferenciaMBean extends TemplateRelatorioProgramaMBean<Egresso> {

	private static final long serialVersionUID = 1422155500042971595L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioEgresso";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelEgresso";
	
	private List<Egresso> egressos = new ArrayList<>();
	
	/** Representa um mapa de Documentos associados ao pos-doc */
	private Map<Long, List<IdentificadorRegistrado>> mapIdentificadores;
	
	/** Representa um mapa de email */
	private Map<Long, String> mapPessoaEmail;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfEgresso geradorRelatorio;
	
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws Exception {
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
		
		long idIes = programaIes.getInstituicaoEnsino().getId();
		long idPrograma = todosProReitor && isModuloProReitor() ? 0 : programaIes.getPrograma().getId();
		long quantidade = getDao(EgressoDao.class).findQuantitativoEgressos(ano, idIes, idPrograma, true);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		result = geradorRelatorio.gerarRelatorio(ano, idPrograma, idIes);
	
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}

	private String gerarRelatorioHTML(Integer ano) {
		boolean pesquisaEmRede = getDao(ProgramaDao.class).isCoordenadoraDeProgramaEmAssociacao(this.programaIes.getPrograma().getId(), this.programaIes.getInstituicaoEnsino().getId()); 
		egressos = getDao(EgressoDao.class).findGeral(ano, null, null, null, this.programaIes.getPrograma().getId(), this.programaIes.getInstituicaoEnsino().getId(), true, null, pesquisaEmRede, true);
				
		if(ValidatorUtil.isEmpty(egressos)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		// Busca a titulação do Egresso
		// No caso do Egresso, busca primeiro o título dele no programa, se não houver, busca em outros
		buscarTituloEgresso();
		
		mapPessoaEmail = getDao(CorreioEletronicoDao.class).findByPessoa(getIdsPessoa());
		
		mapIdentificadores = getDao(IdentificadorRegistradoDao.class).findIdentRegisByPessoa(getPessoas());
		
		for(Egresso egresso : egressos)
			egresso.getPessoa().setIdentificadoresRegistrados(mapIdentificadores.get(egresso.getPessoa().getId()));
		
		return RELATORIO;
	}
	
	private void buscarTituloEgresso(){
		List<TituloPessoaFisica> mapTituloPrograma = getDao(TituloPessoaFisicaDao.class).findTitulosMaisRecenteByPessoasPrograma(getIdsPessoa(), programaIes.getPrograma().getId());
		List<TituloPessoaFisica> mapTituloGeral = getDao(TituloPessoaFisicaDao.class).findTitulosMaisRecenteByPessoasPrograma(getIdsPessoa(), null);
		
		for (Egresso e : egressos) {
			for (TituloPessoaFisica t : mapTituloPrograma) {
				if(t.getPessoaFisica().getId() == e.getPessoaFisica().getId()
						&& t.getGrauAcademico().getId() == e.getDiscente().getGrauAcademico().getId())
					e.getPessoaFisica().setTituloPessoaFisica(t);		
			}
		}
		
		for (Egresso e : egressos) {
			if(e.getPessoaFisica().getTituloPessoaFisica() == null) {
				for (TituloPessoaFisica t : mapTituloGeral) {
					if(t.getPessoaFisica().getId() == e.getPessoaFisica().getId()
							&& t.getGrauAcademico().getId() == e.getDiscente().getGrauAcademico().getId())
						e.getPessoaFisica().setTituloPessoaFisica(t);
				}
			}
		}
	}
	
	private List<Long> getIdsPessoa() {
		List<Long> ids = new ArrayList<Long>();
		for(Egresso egresso : egressos){
			ids.add(egresso.getPessoa().getId());
		}
		return ids;
	}
	
	private List<Pessoa> getPessoas(){
		List<Pessoa> pessoas = new ArrayList<Pessoa>();
		for(Egresso egresso : egressos){
			pessoas.add(egresso.getPessoa());
		}
		return pessoas;
	}

	public List<Egresso> getEgressos() {
		return egressos;
	}

	public void setEgressos(List<Egresso> egressos) {
		this.egressos = egressos;
	}

	public Map<Long, List<IdentificadorRegistrado>> getMapIdentificadores() {
		return mapIdentificadores;
	}

	public void setMapIdentificadores(
			Map<Long, List<IdentificadorRegistrado>> mapIdentificadores) {
		this.mapIdentificadores = mapIdentificadores;
	}

	public Map<Long, String> getMapPessoaEmail() {
		return mapPessoaEmail;
	}

	public void setMapPessoaEmail(Map<Long, String> mapPessoaEmail) {
		this.mapPessoaEmail = mapPessoaEmail;
	}

}
