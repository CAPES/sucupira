package br.gov.capes.eleicao.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.eleicao.dao.DefinirIndicaveisDao;
import br.gov.capes.eleicao.dominio.GrupoElegivel;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorDefinirIndicaveis  extends ProcessadorSucupira {
	
	@Inject
	private DefinirIndicaveisDao dao;
	
	public void salvarAlterar(GrupoElegivel obj) throws DAOException, NegocioException {
		
		validar(obj);
		
		setaInfoUsuario(obj);
		
		List<GrupoElegivel> findByFields = dao.findByFields(GrupoElegivel.class,new String[]{"nome","ativo"},new Object[] {obj.getNome(),true});
		
		if(findByFields != null ) {

			for(GrupoElegivel grupoBD : findByFields) {
		
				if(grupoBD.getId() != obj.getId()  )
					throw new NegocioException("Já existente um grupo de indicáveis cadastrado com o mesmo nome");
			}
		}
		dao.clearSession();
		saveOrUpdate(obj);
	}
	
	private void validar(GrupoElegivel obj) throws NegocioException {
		
		if(obj.getNome() == null || obj.getNome().trim().compareToIgnoreCase("") == 0 )
			throw new NegocioException("Nome : Campo Obrigatório não informado");
		
		if(obj.getDescricao() == null || obj.getDescricao().trim().compareToIgnoreCase("") == 0 )
			throw new NegocioException("Descrição : Campo Obrigatório não informado");
		
		if(obj.getConsulta() == null || obj.getConsulta().trim().compareToIgnoreCase("") == 0 )
			throw new NegocioException("Consulta : Campo Obrigatório não informado");
		
		
//		if(obj.getQtdMaxIndicacoes() == null || obj.getQtdMaxIndicacoes() <= 0)
//			throw new NegocioException("A quantidade máxima de indicações precisa ser maior que zero.");
		
	}

	public List<GrupoElegivel> consultar(GrupoElegivel objConsulta, PaginacaoListagem paginacao) throws DAOException{
		return dao.findAll(objConsulta,paginacao);
	}
	
	public void remove(GrupoElegivel obj) throws DAOException {
		setaInfoUsuario(obj);
		obj.setAtivo(false);
		saveOrUpdate(obj);
	}
	
	private void setaInfoUsuario(GrupoElegivel obj) {
		obj.setDsUsuarioUltimaAlteracao(getInfoUsuario().getUsuario().getLogin());
		obj.setDhUltimaAlteracao(new Date());
		if(obj.getDataCadastro() == null)
			obj.setDataCadastro(new Date());
	}
	
	public GrupoElegivel findbyPrimaryKey(long id) {
		return dao.findByPrimaryKey(GrupoElegivel.class, id);
	}
}
