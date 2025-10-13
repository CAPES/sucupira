package br.gov.capes.sucupira.lattes.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.hibernate.Session;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.lattes.dominio.CurriculoLattes;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar o cadastro/atualização dos curriculos lattes no Sucupira.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorCurriculoLattes extends ProcessadorSucupira{
	
	@Inject
	private EntityManager entityManager;
	
	@Inject
	protected ServicoPessoa servicoPessoa;
	
	public void cadastrar(CurriculoLattes curriculo, UsuarioSucupira usuario) throws DAOException {
		curriculo.setDhUltimaAlteracao(new Date());
		curriculo.setDsUsuarioUltimaAlteracao(usuario.getLogin());
		getGenericDao().save(curriculo);
	}
	
	public void cadastrar(List<CurriculoLattes> curriculos, UsuarioSucupira usuario) throws DAOException {
		try {
			for(CurriculoLattes curriculo : curriculos){
				curriculo.setDhUltimaAlteracao(new Date());
				curriculo.setDsUsuarioUltimaAlteracao(usuario.getLogin());
				save(curriculo);
			}
			getSession().flush();
		} finally{
			getSession().clear();
		}
		
	}
	
	public void atualizar(CurriculoLattes curriculo, UsuarioSucupira usuario) throws DAOException {
		if(ValidatorUtil.isNotEmpty(curriculo) && ValidatorUtil.isNotEmpty(curriculo.getXmlCurriculo()))
			getGenericDao().updateFields(CurriculoLattes.class, 
				new String[]{"xmlCurriculo","dataUltimaAtualizacaoCurriculo","dh_ultima_alteracao","ds_usuario_ultima_alteracao"}, 
				new Object[]{curriculo.getXmlCurriculo(), curriculo.getDataUltimaAtualizacaoCurriculo(), new Date(),usuario.getLogin()}, 
				new String[]{"id"}, new Object[]{curriculo.getId()});
	}
	
	public void cadastrarAssociacaoPessoaCNPQ(Long idPessoa, Long nrCNPQ, UsuarioSucupira usuario) throws ArqException {
		if(!getDao(IdentificadorRegistradoDao.class).existeIdentificador(idPessoa, TipoIdentificadorRegistrado.LATTES, nrCNPQ.toString(), Pais.PAIS_BRASIL)
			&& !servicoPessoa.existeIdentificadorLattes(nrCNPQ.toString())){
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			TipoIdentificadorRegistrado tpIdent = new TipoIdentificadorRegistrado();
			Pais pais = new Pais();
			pais.setId(Pais.PAIS_BRASIL);
			Pessoa pessoa = new PessoaFisica();
			pessoa.setId(idPessoa);
			tpIdent.setId(TipoIdentificadorRegistrado.LATTES);
			ir.setNumeroIdentificadorRegistrado(nrCNPQ.toString());
			ir.setTipoIdentificadorRegistrado(tpIdent);
			ir.setPessoa(pessoa);
			ir.setDsUsuarioUltimaAlteracao(usuario.getLogin());
			ir.setDhUltimaAlteracao(new Date());
			ir.setPaisExpedidor(pais);		
			servicoPessoa.cadastrarIdentificadorRegistrado(ir, usuario);
		}
	}
	
	private Session getSession(){
		return (Session)entityManager.getDelegate();
	}
	
	private void save(CurriculoLattes obj)  {
		getSession().persist(obj);
	}
	
}