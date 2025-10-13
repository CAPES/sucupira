package br.gov.capes.sucupira.avaliacao.analise_ficha.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;

@Stateless
public class ModeloAnaliseFichaDao {

	@Inject
	private EntityManager em;
	
	@Inject
	@Named("genericDao")
	private GenericDao dao;
	
	public Date getUltimaAtualizacao() {
		return ParserUtil.parseDate(em.createQuery("SELECT MAX(dhUltimaAlteracao) FROM ModeloAnaliseFicha").getSingleResult());
	}
	
	public List<ModeloAnaliseFicha> findAll(){
		return dao.findAll(ModeloAnaliseFicha.class);
	}
	
	public List<ModeloAnaliseFicha> findAtivos(){
		return dao.getAllAtivos(ModeloAnaliseFicha.class);
	}
	
	public List<ModeloAnaliseFicha> findAtivosProjetado(){
		String sql = "SELECT maf.ID_MODELO_ANALISE_FICHA, " +
					 "		 maf.NM_MODELO_ANALISE, " +
					 "		 maf.NR_MODELO_TIPO_ANALISE, " +
					 "		 maf.NR_TIPO_ANALISE " + 
					 "FROM PPG_AVALIACAO.MODELO_ANALISE_FICHA maf " + 
					 "WHERE maf.IN_ATIVO = :ativo ";
		
		Query q = em.createNativeQuery(sql)
				.setParameter("ativo", Boolean.TRUE);
		
		List<Object[]> list = q.getResultList();
		
		List<ModeloAnaliseFicha> result = new ArrayList<ModeloAnaliseFicha>();
		for (Object[] obj : list) {
			int i = 0;
			
			ModeloAnaliseFicha modelo = new ModeloAnaliseFicha();
			modelo.setId(ParserUtil.parseLong(obj[i++]));
			modelo.setNome(ParserUtil.parseString(obj[i++]));
			modelo.setModeloTipoAnaliseId(ParserUtil.parseLong(obj[i++]));
			modelo.setTipoAnaliseId(ParserUtil.parseLong(obj[i++]));
			
			result.add(modelo);
		}
		
		return result;
	}
	
	public ModeloAnaliseFicha findAtivoByTipoAnalise(long tipoAnaliseId){
		List<ModeloAnaliseFicha> list = dao.findByFields(ModeloAnaliseFicha.class,new String[] {"tipoAnaliseId","ativo"},new Object[] {tipoAnaliseId, true});
		if (list != null && !list.isEmpty()) {
			return list.iterator().next();
		}
		return null;
	}
	
	public boolean exists(long id) {
		return ParserUtil.parseLong(em.createQuery("SELECT id FROM ModeloAnaliseFicha WHERE id = :id").setParameter("id", id).getSingleResult()) > 0;
	}
	
	public void atualizaCampo(long id, String campo, Object valor) throws DAOException {
		dao.updateField(ModeloAnaliseFicha.class, id, campo, valor);
	}
	
	public void saveOrUpdate(ModeloAnaliseFicha modelo) throws DAOException {
		dao.save(modelo);
	}
	
	public void saveOrUpdateAll(List<ModeloAnaliseFicha> modelos) throws DAOException {
		dao.save(modelos);
	}
	
	public void deleteAll(List<ModeloAnaliseFicha> modelos) throws DAOException {
		dao.remove(modelos);
	}
	
	public void detach(ModeloAnaliseFicha modelo) {
		dao.detach(modelo);
	}

	public ModeloAnaliseFicha findByModeloTipoAnaliseId(long modeloTipoId) {
		return dao.findByExactField(ModeloAnaliseFicha.class, "modeloTipoAnaliseId", modeloTipoId);
	}
}
