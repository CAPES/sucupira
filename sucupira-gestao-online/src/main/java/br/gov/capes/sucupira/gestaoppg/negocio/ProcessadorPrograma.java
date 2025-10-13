package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaIdiomaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIdioma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.validador.DadosCadastraisValidador;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável pelas regras de negócio de programa 
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorPrograma extends ProcessadorSucupira {
	
	@EJB
	private ProcessadorAreaConcentracaoPrograma processadorAreaConcentracao;
	
	@Inject
	private DadosCadastraisValidador validador;
	
	public ProcessadorPrograma() {
		super();
	}

	public ProcessadorPrograma(ProcessadorAreaConcentracaoPrograma processadorAreaConcentracao,
			DadosCadastraisValidador validador) {
		super();
		this.processadorAreaConcentracao = processadorAreaConcentracao;
		this.validador = validador;
	}

	/**
	 * Valida os dados a serem cadastrados
	 * @param programa
	 * @throws NegocioException
	 */
	private void validate(Programa programa) throws NegocioException {
		validador.validaCadastro(programa);
	}

	/**
	 * Cadastra os dados básicos de um programa
	 * @param programa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrar(Programa programa) throws DAOException, NegocioException {
		
		validate(programa);
		
		SituacaoPrograma situacaoAtual = null;
		if(programa.getId() == 0){
			situacaoAtual = programa.getSituacaoPrograma();
			programa.setSituacaoPrograma(null);
		}
		
		save(programa);

		if(situacaoAtual != null){
			situacaoAtual.setPrograma(programa);
			save(situacaoAtual);
			programa.setSituacaoPrograma(situacaoAtual);
			save(programa);
		}
		
		saveNomeIngles(programa);
		
		saveTiposRegimeLetivo(programa, programa.getHistoricoTipoRegimeLetivo());
		
		saveAreaConhecimento(programa);
	}

	/**
	 * Salva o nome em inglês do programa
	 * @param programa
	 * @throws DAOException 
	 */
	private void saveNomeIngles(Programa programa) throws DAOException {
		ProgramaIdioma programaIdioma = getDao(ProgramaIdiomaDao.class).findByProgramaSgIdioma(programa.getId(), Idioma.ID_INGLES);
		if(isNotEmpty(programa.getNomeIngles())){
			if(isEmpty(programaIdioma)){
				programaIdioma = new ProgramaIdioma();
				programaIdioma.setIdPrograma(programa.getId());
				programaIdioma.setIdIdioma(Idioma.ID_INGLES);
			}
			programaIdioma.setNomeIngles(programa.getNomeIngles());
			save(programaIdioma);
		} else {
			if(isNotEmpty(programaIdioma)){
				remove(programaIdioma);
			}
		}
	}
	
	/**
	 * Salva os tipos de regimes letivos assicioados ao programa
	 * @param historicoTipoRegimeLetivo
	 * @throws DAOException 
	 */
	private void saveTiposRegimeLetivo(Programa programa, Collection<ProgramaTipoRegimeLetivo> historicoTipoRegimeLetivo) throws DAOException {
		Collection<ProgramaTipoRegimeLetivo> listaPtParaRemover = getDao(ProgramaTipoRegimeLetivoDao.class).findByProgramaNotIn(programa.getId(), SucupiraUtil.getIdsObjetos(historicoTipoRegimeLetivo));
		for(ProgramaTipoRegimeLetivo ptParaRemover : listaPtParaRemover){
			remove(ptParaRemover);
		}
		
		for(ProgramaTipoRegimeLetivo ptToSave : historicoTipoRegimeLetivo){
			if(ptToSave.getId() == 0){
				ptToSave.setPrograma(programa);
				save(ptToSave);
			}
		}
	}

	/**
	 * Salva as areas de concentração de um programa
	 * @param programa
	 * @throws DAOException
	 */
	private void saveAreaConhecimento(Programa programa) throws DAOException {
		
		processadorAreaConcentracao.removerAreas(programa.getAreasConcentracaoRemovidas());
		
		processadorAreaConcentracao.saveAreas(programa, programa.getAreasConcentracaoPrograma());
		
	}

	public Programa migraPrograma(Programa programaOrigem, InstituicaoEnsino iesDestino) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(iesDestino))
			throw new NegocioException("A instituição de destino da migração não foi informada.");
		
		if (ValidatorUtil.isEmpty(programaOrigem))
			throw new NegocioException("O programa de origem da migração não foi informado.");
		
		Programa programaOrigemBD = getGenericDao().findByPrimaryKey(programaOrigem);
		
		Date dataRecomendacao = getDao(ProgramaDao.class).findDataRecomendacao(programaOrigem.getId());
		
		Programa novoPrograma = MigracaoProgramaHelper.buildPrograma(programaOrigemBD.getNome(), programaOrigemBD.getNomeIngles(), 
				programaOrigemBD.getModalidade(),programaOrigemBD.getAreaConhecimento(), dataRecomendacao, 
				iesDestino, new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
		
		Iterator<ProgramaTipoRegimeLetivo> regimes = programaOrigemBD.getHistoricoTipoRegimeLetivo().iterator();
		novoPrograma.setHistoricoTipoRegimeLetivo(new ArrayList<ProgramaTipoRegimeLetivo>());
		while (regimes.hasNext()){
			ProgramaTipoRegimeLetivo clone = CloneUtil.clone(regimes.next());
			clone.setId(0);
			clone.setPrograma(null);
			
			novoPrograma.getHistoricoTipoRegimeLetivo().add(clone);
		}
		
		try {
			cadastrar(novoPrograma);
			return novoPrograma;
		} catch (Exception e){
			NegocioException ex = new NegocioException("Ocorreu um erro ao criar o programa de destino.", e);
			
			if (e instanceof NegocioException)
				ex.getListaMensagens().addAll(((NegocioException) e).getListaMensagens());
			
			throw ex;
		}
	}
	
	public void setProcessadorAreaConcentracao(ProcessadorAreaConcentracaoPrograma processadorAreaConcentracao) {
		this.processadorAreaConcentracao = processadorAreaConcentracao;
	}
	
	public ListaMensagens validaAdicionarTipoRegimeLetivo(ProgramaTipoRegimeLetivo programaTipoRegimeLetivo, Programa obj) {
		return validador.validaAdicionarTipoRegimeLetivo(programaTipoRegimeLetivo, obj);
	}
	
	public void validaAdicionarAreaConcentracao(AreaConcentracaoPrograma areaConcentracao, Programa obj) throws NegocioException {
		validador.validaAdicionarAreaConcentracao(areaConcentracao, obj);
	}
	
	public void validaRemoverAreaConcentracao(AreaConcentracaoPrograma areaConcentracao) throws NegocioException {
		validador.validateRemoverAreaConcentracao(areaConcentracao);
	}
	
	public void validaDadosObrigatorios(Programa obj, boolean isPerfilDAV) throws NegocioException {
		validador.validaDadosObrigatorios(obj, isPerfilDAV);
	}
	
	public void validaAbaDadosInstitucionais(Programa obj) throws NegocioException {
		validador.validaAbaDadosInstitucionais(obj);
	}
	
	public void validaAbaDadosCursos(Programa obj, String ultimaSituacaoDoCursoAlterado) throws NegocioException {
		validador.validaAbaDadosCursos(obj, ultimaSituacaoDoCursoAlterado);
	}
	
}