package br.gov.capes.sucupira.coletaonline.jsf;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.CoordenadorProgramaLocalDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Apenas os casos de uso do módulo do coleta online deverão estender esta classe
 * 
 * @author Thalisson Muriel
 *
 * @param <T>
 */
public abstract class ColetaOnlineMBean<T> extends ProgramaIesMBean<T> {
	
	/** Indica o identificador do objeto manipulado */
	private long idObj;
	
	/** Indica que a alteração é iniciada no caso de uso de envio de dados do coleta */
	private boolean alteracaoColeta;
	
	public abstract String preAlterar() throws Exception;
	
	/**
	 * Responsável por realizar a alteração de uma dado com pendência no envio do coleta
	 * 
	 * @return
	 */
	public String preAlterarColeta(long idObj) throws Exception{
		this.idObj = idObj;
		alteracaoColeta = true;
		return preAlterar();
	}
	
	/**
	 * Responsável por recuperar os dados do objeto manipulado no MBean
	 * 
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	public void recuperaObjModel() throws Exception{
		if(isAlteracaoColeta())
			((PersistDB)getObj()).setId(idObj);
		else if(model != null)
			obj = model.getRowData();
		
		obj = (T)getGenericDao().findByPrimaryKey((PersistDB)getObj());
		
		setAlteracaoColeta(false);
	}
	
	/**
	 * Responsável por recuperar as Insituições de Ensino
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Long getIdIesCoordenacao(){		
		Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_VISUALIZAR_DADOS_OUTRAS_IES);
		//Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = false;
		long idIes = 0;		
		if(getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && ! getProgramaIesAtual().getPrincipal() && ! permiteCoordenadorLocalVisualizarDadosOutrasIes) {
			idIes = getProgramaIesAtual().getInstituicaoEnsino().getId();
		}
		return idIes;		
	}
	
	/**
	 * Verifica se o usuário está logado e com o programa e ies preenchido.
	 * @return
	 */
	public boolean isUsuarioLogadoComProgramaIes(){
		ProgramaInstituicaoEnsino pies = getProgramaIesAtual();
		return 	ValidatorUtil.isNotEmpty(getUsuarioLogado()) &&
				ValidatorUtil.isNotEmpty(getUsuarioLogado().getPessoaFisica()) &&
				ValidatorUtil.isNotEmpty(pies) &&
				ValidatorUtil.isNotEmpty(pies.getPrograma()) &&
				ValidatorUtil.isNotEmpty(pies.getInstituicaoEnsino());
	}
	
	/**
	 * Verifica se é permitido a alteração de uma entidade com base no nome do parametro.
	 * @param nmParametro
	 * @return
	 */
	private boolean isPermiteAlerarEntidadeByParametro(String nmParametro){
		return 	isUsuarioLogadoComProgramaIes() && 
				(
					isModuloProReitor() ||
					(getProgramaIesAtual().getPrincipal() != null && getProgramaIesAtual().getPrincipal()) ||
					ParametroHelper.getInstance().getParametroBoolean(nmParametro) ||
					getDao(CoordenadorProgramaLocalDao.class).isCoordenadorIesPrincipal(getUsuarioLogado().getPessoaFisica().getId(), getProgramaAtual().getId(), getIesAtual().getId())
				);
	}
	
	public boolean isPermiteAlterarDadosCadastrais() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_DADOS_CADASTRAIS); 
	}
	
	public boolean isPermiteAlterarDisciplinas() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_DISCIPLINAS);
	}
	
	public boolean isPermiteAlterarLinhasPesquisa() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_LINHAS_PESQUISA);
	}
	
	public boolean isPermiteAlterarProjetosPesquisa() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_PROJETOS_PESQUISA);
	}
	
	public boolean isPermiteAlterarPropostaPrograma() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_PROPOSTA_PROGRAMA);
	}
	
	public boolean isPermiteAlterarProducoesRelevantes() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_PRODUCOES_RELEVANTES);
	}	
	
	public boolean isPermiteCoordLocalAlterarDiscentesOutrasIes() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_DISCENTES);
	}
	
	public boolean isPermiteCoordLocalAlterarDocentesOutrasIes() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_DOCENTES);
	}
	
	public boolean isPermiteCoordLocalAlterarParticipantesOutrasIes() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_PARTICIPANTES);
	}
	
	public boolean isPermiteCoordLocalAlterarProducoesOutrasIes() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_PRODUCOES);
	}
	
	public boolean isPermiteCoordLocalAlterarTrabalhosOutrasIes() throws DAOException {
		return 	isPermiteAlerarEntidadeByParametro(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_TRABALHOS);
	}
	
	/**
	 * Responsável por recuperar os dados do objeto manipulado no MBean.
	 * 
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	public T recuperaObj(long id) throws Exception{
		if(isAlteracaoColeta()){
			setAlteracaoColeta(false);
			return (T)getGenericDao().findByPrimaryKey(((PersistDB)getObj()).getClass(), idObj);
		}
		else{
			setAlteracaoColeta(false);
			return (T)getGenericDao().findByPrimaryKey(((PersistDB)getObj()).getClass(), id);
		}
	}

	public long getIdObj() {
		return idObj;
	}

	public void setIdObj(long idObj) {
		this.idObj = idObj;
	}

	public boolean isAlteracaoColeta() {
		return alteracaoColeta;
	}

	public void setAlteracaoColeta(boolean alteracaoColeta) {
		this.alteracaoColeta = alteracaoColeta;
	}

}
