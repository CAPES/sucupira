package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.faces.model.SelectItem;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Abstract responsável pela Diligência
 * 
 * @author Taeko Elias
 *
 */
public class AbstractDiligenciaMBean extends SucupiraMBean<AbstractDiligencia> {
	
	/** Indica um tipo de Subdiligência */
	private List<SelectItem> tiposSudDiligencia;
	
	/**
	 * Remove um tipo de Diligência
	 * 
	 * @param idTipoSubDiligencia
	 */
	protected void removerTipoDiligencia(long idTipoSubDiligencia){
		
		if (ValidatorUtil.isNotEmpty(tiposSudDiligencia)) {
			
			for (SelectItem item : tiposSudDiligencia){
				
				if (((long) item.getValue()) == idTipoSubDiligencia){
					
					tiposSudDiligencia.remove(item);
					break;
				}
				
			}
			
		}
		
	}
	
	/**
	 * Método responsável por restaurar um tipo de Diligência 
	 * 
	 * @param idTipoSubDiligencia
	 * @throws DAOException
	 */
	protected void restaurarTipoDiligencia(long idTipoSubDiligencia) throws DAOException{
		TipoSubDiligencia tipo = getGenericDao().findByPrimaryKey(TipoSubDiligencia.class, idTipoSubDiligencia);
		
		if (ValidatorUtil.isNotEmpty(tiposSudDiligencia)) {
			
			boolean existe = false;
			
			for (SelectItem item : tiposSudDiligencia){
				
				if (((long) item.getValue()) == idTipoSubDiligencia){
					
					existe = true;
					break;
				}
				
			}
			
			if (!existe)
				tiposSudDiligencia.add(new SelectItem(tipo.getId(), tipo.getNome()));
			
		} else {
			tiposSudDiligencia = new ArrayList<SelectItem>();
			tiposSudDiligencia.add(new SelectItem(tipo.getId(), tipo.getNome()));
		}
	}
	
	public AbstractDiligencia getDiligenciaProposta(){
		if (ValidatorUtil.isEmpty(obj)){
			obj = new DiligenciaProposta();
			((DiligenciaProposta) obj).inicializarDados();
		}
		return obj;
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação.
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(
				getGenericDao().findAll(EtapaAvaliacao.class,
						"nmEtapaAvaliacao", "ASC"), "id", "nmEtapaAvaliacao");
	}

	public Collection<SelectItem> getTiposSubDiligencia(){
		return tiposSudDiligencia;
	}

	protected void setListaTiposSudDiligencia(List<SelectItem> tiposSudDiligencia) {
		this.tiposSudDiligencia = tiposSudDiligencia;
	}
	/**
	 * Método responsável por retornar o número de relatórios pendentes
	 * 
	 * @return
	 */
	public long getQntRelatorioPendenteCadastro(){

		if (getUsuarioLogado().getConsultor() != null)	{
			if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getConsultor().getAreasAvaliacao())){
				List<Long> idsArea = new ArrayList<Long>();
				for (AreaAvaliacao area : getUsuarioLogado().getConsultor().getAreasAvaliacao()){
					idsArea.add(area.getId());
				}
				return getDao(DiligenciaDao.class).qntRelatorioPendenteCadastro(idsArea, getUsuarioLogado().getConsultor().getEventosSAE());
			} else 
				return 0;
		} else {
			return 0;
		}
			
	}
	/**
	 * Método responsável por informar o número de Diligências em progresso
	 * 
	 * @return
	 */
	public long qntDiligenciaEmProgresso(){
		
		if (!getAreasAvaliacaoUsuarioLogado().isEmpty())
			return getDao(DiligenciaDao.class).qntDiligenciaEmProgresso(getAreasAvaliacaoUsuarioLogado());
		else
			return 0;
	}
	/**
	 * Método que informa se à usuário logado na área de avaliação
	 * 
	 * @return
	 */
	protected List<Long> getAreasAvaliacaoUsuarioLogado(){
		List<Long> areas = new ArrayList<Long>();
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR ){
			for (AreaAvaliacao a : getUsuarioLogado().getConsultor().getAreasAvaliacao())
				areas.add(a.getId());
		} else if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA){
			areas.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
		}
		return areas;
	}
	/**
	 * Método se verifica se exite uma Diligência disponível
	 * 
	 * @return
	 */
	public boolean existeDiligenciaDisponivelAcesso(){
		
		long esperandoReenvio = 0;
		if (!getAreasAvaliacaoUsuarioLogado().isEmpty())
			esperandoReenvio = getDao(DiligenciaDao.class).qntPendenteRetorno(getUsuarioLogado().getPessoaFisica().getId());
		long emProgresso = qntDiligenciaEmProgresso();
		long relatorioPendente = getQntRelatorioPendenteCadastro();
		
		return (esperandoReenvio > 0 || emProgresso > 0 || relatorioPendente > 0);
		
	}
	
	/**
	 * Responsável por verificar se o usuário pode visualizar a pessoa que realizou a operação sobre a diligência.
	 */
	public boolean isPermiteVisualizarUsuarioHistorico(){
		if(getModuloAtual() == Modulo.PORTAL_PRO_REITOR)
			return false;
		return true;
	}
	
	public long getQntDiligenciasExpiradas(){
		return getDao(DiligenciaDao.class).qntDiligenciasExpiradas();
	}
}
