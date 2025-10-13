package br.gov.capes.corporativo.jsf;

import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.corporativo.dao.GrauAcademicoDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;

@Named
@RequestScoped
public class GrauAcademicoMBean extends AbstractMBean{
	
	/**
	 * Recupera todos os graus acadêmicos
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getGraus() throws Exception{
		return toSelectItens(getDao(GrauAcademicoDao.class).findAllProjetada(), "id", "denominacao");
	}
	
	/**
	 * Recupera todos os níveis de pós-graduação
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getGrausPosGraduacao() throws Exception{
		List<GrauAcademico> graus = getDao(GrauAcademicoDao.class).findByIds(SucupiraUtil.getIdsObjetos(GrauAcademico.getGrausPosGraduacao()));
		return toSelectItens(graus, "id", "denominacao");
	}
	
	/**
	 * Retorna os graus acadêmicos disponíveis para o programa
	 * @param idPrograma
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getGrausByPrograma(long idPrograma) throws Exception{
		return toSelectItens(getDao(GrauAcademicoDao.class).findProjetadoByPrograma(idPrograma), "id", "denominacao");
	}
	
	/**
	 * Recupera os níveis de titulação de docentes e participantes externos
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getGrausTitulacao() {
		List<GrauAcademico> graus = getDao(GrauAcademicoDao.class).findByIds(SucupiraUtil.getIdsObjetos(GrauAcademico.getGrausPosGraduacao()));
		graus.add(new GrauAcademico(GrauAcademico.BACHARELADO));
		return toSelectItens(graus, "id", "denominacao");
	}
	
}
