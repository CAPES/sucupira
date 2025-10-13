package br.gov.capes.arq.negocio;

import java.util.Collection;
import java.util.Date;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Processador padrão deve ser estendido por todos os processadores criados. 
 * 
 * É o responsável por realizar a execução de todas as regras de negócios, além de ser executado 
 * em um ambiente transacional.
 * 
 * @author Mário Melo
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public abstract class ProcessadorCadastro {
	
	/** Responsável por concentrar todos comportamentos comuns as entidades que farão 
	 * acesso aos dados */
	@Inject
	@Named
	protected GenericDao genericDao;
	
	/** Responsável pelo envio de emails */
	@EJB
	protected ServiceEmail serviceEmail;
	
    /**
     * Incluir objeto no repositório
     * 
     * @param objeto
     * @throws java.lang.Exception
     */
	@AcessoPermitido
    public void save(PersistDB objeto) throws DAOException{
    	genericDao.save(objeto);
    }
	
	/**
	 * Responsável por salvar/atualizar uma coleção de objetos.
	 * 
	 * @param lista
	 * @throws DAOException
	 */
	@AcessoPermitido
    public <T extends PersistDB> void save(Collection<T> lista) throws DAOException{
		try {
			genericDao.save(lista);
		} catch (Exception e) {
			throw new DAOException(e);
		}
    }

    /**
     * Atualizar objeto do repositório
     * 
     * @param objeto
     * @throws java.lang.Exception
     */
    @AcessoPermitido
	public void update(PersistDB objeto) throws DAOException{
		genericDao.update(objeto);
    }
	
	/**
	 * Salvar objeto no repositório
	 * 
	 * @param objeto
	 * @throws DAOException
	 */
	@AcessoPermitido
	public void saveOrUpdate(PersistDB objeto) throws DAOException{
		if(objeto.getId() == 0)
			genericDao.save(objeto);
		else		
			genericDao.update(objeto);
    }
	
	
	/**
	 * Salvar objeto no repositório
	 * 
	 * @param objeto
	 * @throws DAOException
	 */
	@AcessoPermitido
	public void saveOrUpdateMerge(PersistDB objeto) throws DAOException{
		if(objeto.getId() == 0)
			genericDao.save(objeto);
		else		
			genericDao.updateMerge(objeto);
    }
	
	
	/**
     * Atualizar objeto do repositório
     * 
     * @param objeto
     * @throws java.lang.Exception
     */
	@AcessoPermitido
	public void persist(PersistDBLog obj, String usuario,Date dataAlteracao) throws DAOException{
		genericDao.persist(obj, usuario, dataAlteracao);
    }

    /**
     * Excluir objeto do repositório
     * 
     * @param objeto
     * @throws java.lang.Exception
     */
	@AcessoPermitido
	public void remove(PersistDB objeto) throws DAOException{		
		genericDao.remove(objeto);		
    }
	
	@AcessoPermitido
	public <T extends PersistDB> void remove(Collection<T> objeto) throws DAOException{		
		genericDao.remove(objeto);		
    }
	
	protected GenericDao getGenericDao(){
		return genericDao;
	}
	
	/**
	 * Responsável por recuperar um DAO
	 * 
	 * @param type
	 * @return
	 */
	protected static <T> T getDao(Class<T> type){
		return BeanUtil.getBean(type);
	}
	
	/**
	 * Responsável por enviar um email
	 * 
	 * @param email
	 * @param assunto
	 * @param conteudo
	 */
	@AcessoPermitido
	protected void enviarEmail(String email, String assunto, String conteudo){
		if(ValidatorUtil.isEmpty(email) || ValidatorUtil.isEmpty(assunto) || ValidatorUtil.isEmpty(conteudo)) 
			return;
		
		MailBody mailBody = new MailBody();
		mailBody.setEmail(email);
		mailBody.setAssunto(assunto);
		mailBody.setMensagem(conteudo);
		
		serviceEmail.send(mailBody);
	}
	
	public static final boolean isEmpty(Object o){
		return ValidatorUtil.isEmpty(o);
	}
	
	public static final boolean isNotEmpty(Object o){
		return ValidatorUtil.isNotEmpty(o);
	}
	
}