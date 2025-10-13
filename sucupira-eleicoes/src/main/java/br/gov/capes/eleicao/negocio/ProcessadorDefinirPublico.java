package br.gov.capes.eleicao.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.eleicao.dao.DefinirPublicoDao;
import br.gov.capes.eleicao.dominio.GrupoEleitor;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorDefinirPublico  extends ProcessadorSucupira {
	
	@Inject
	private DefinirPublicoDao dao;
	
	public void salvarAlterar(GrupoEleitor obj) throws DAOException, NegocioException {
		
		validar(obj);
		
		setaInfoUsuario(obj);
		
		List<GrupoEleitor> findByFields = dao.findByFields(GrupoEleitor.class,new String[]{"nome","ativo"},new Object[] {obj.getNome(),true});
		
		if(findByFields != null ) {

			for(GrupoEleitor grupoBD : findByFields) {
		
				if(grupoBD.getId() != obj.getId()  )
					throw new NegocioException("Já existente um público cadastrado com o mesmo nome");
			}
		}
		dao.clearSession();
		saveOrUpdate(obj);
	}
	
	private void validar(GrupoEleitor obj) throws NegocioException {
		
		if(obj.getNome() == null || obj.getNome().trim().compareToIgnoreCase("") == 0 )
			throw new NegocioException("Nome : Campo Obrigatório não informado");
		
		if(obj.getDescricao() == null || obj.getDescricao().trim().compareToIgnoreCase("") == 0 )
			throw new NegocioException("Descrição : Campo Obrigatório não informado");
		
		if(obj.getConsulta() == null || obj.getConsulta().trim().compareToIgnoreCase("") == 0 )
			throw new NegocioException("Consulta : Campo Obrigatório não informado");
		
		
		if(obj.getQtdMaxIndicacoes() == null || obj.getQtdMaxIndicacoes() <= 0)
			throw new NegocioException("A quantidade máxima de indicações precisa ser maior que zero.");
		
		try {
			Integer.parseInt(obj.getQtdMinIndicacoes().toString());
		}
		catch(NumberFormatException e) {
			throw new NegocioException(obj.getQtdMinIndicacoes().toString() + " : Quantidade Mínima deve ser um número formado por um ou mais dígitos.");
		}
		
		if(obj.getQtdMaxIndicacoes() != null && obj.getQtdMinIndicacoes() != null && obj.getQtdMinIndicacoes() > obj.getQtdMaxIndicacoes())
			throw new NegocioException("Quantidade Mínima naõ pode ser maior que Quantidade Máxima de indicações");
		
	}

	public List<GrupoEleitor> consultar(GrupoEleitor objConsulta, PaginacaoListagem paginacao) throws DAOException{
		return dao.findAll(objConsulta,paginacao);
	}
	
	public void remove(GrupoEleitor obj) throws DAOException {
		setaInfoUsuario(obj);
		obj.setAtivo(false);
		saveOrUpdate(obj);
	}
	
	private void setaInfoUsuario(GrupoEleitor obj) {
		obj.setDsUsuarioUltimaAlteracao(getInfoUsuario().getUsuario().getLogin());
		obj.setDhUltimaAlteracao(new Date());
		if(obj.getDataCadastro() == null)
			obj.setDataCadastro(new Date());
	}
	
	public GrupoEleitor findbyPrimaryKey(long id) {
		return dao.findByPrimaryKey(GrupoEleitor.class, id);
	}
}
