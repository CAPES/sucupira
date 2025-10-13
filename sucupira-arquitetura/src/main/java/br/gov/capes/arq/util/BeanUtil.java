package br.gov.capes.arq.util;

import java.util.Set;

import javax.enterprise.context.spi.CreationalContext;
import javax.enterprise.inject.spi.AnnotatedType;
import javax.enterprise.inject.spi.Bean;
import javax.enterprise.inject.spi.BeanManager;
import javax.enterprise.inject.spi.InjectionTarget;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;

/**
 * Classe utilitária para o acesso aos beans do CDI através de seu contexto,
 * sem a necessidade de utilizar o @inject.
 * 
 * @author Mário Melo
 *
 */
public class BeanUtil {

	public static <T> T getBean(Class<T> type) throws ConfiguracaoAmbienteException {

		try{
			InitialContext ctx = new InitialContext();

			BeanManager beanManager = (BeanManager) ctx.lookup("java:comp/BeanManager");
			
			if(beanManager == null)
				return null;
			
			return getBean(type,beanManager);
		}catch(NamingException ex){
			throw new ConfiguracaoAmbienteException(ex);
		}

	}
	
	/**
	 * Retorna um Bean
	 * 
	 * @param type
	 * @param beanManager
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 */
	public static <T> T getBean(Class<T> type, BeanManager beanManager) throws ConfiguracaoAmbienteException{
		
		if(beanManager == null)
			return getBean(type);
		
		Set<Bean<?>> beans = beanManager.getBeans(type);

		if (beans == null || beans.isEmpty()) {
			throw new ConfiguracaoAmbienteException("Não pode ser localizado o bean " + type.getName());
		}

		Bean<?> bean = beans.iterator().next();

		CreationalContext<?> context = beanManager.createCreationalContext(bean);

		@SuppressWarnings("unchecked")
		T result = (T) beanManager.getReference(bean, bean.getBeanClass(),context);

		return result;
	}
	
	/**
	 * Retorna o nome de um Bean
	 * 
	 * @param type
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 */
	public static <T> String getBeanName(Class<T> type) throws ConfiguracaoAmbienteException {

		try{
			InitialContext ctx = new InitialContext();

			BeanManager beanManager = (BeanManager) ctx.lookup("java:comp/BeanManager");

			return getBeanName(type,beanManager);
		}catch(NamingException ex){
			throw new ConfiguracaoAmbienteException(ex);
		}

	}
	
	/**
	 * Retorna o nome de um Bean
	 * 
	 * @param type
	 * @param beanManager
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 */
	public static <T> String getBeanName(Class<T> type, BeanManager beanManager) throws ConfiguracaoAmbienteException{

		Set<Bean<?>> beans = beanManager.getBeans(type);

		if (beans == null || beans.isEmpty()) {
			throw new ConfiguracaoAmbienteException("Não pode ser localizado o bean " + type.getName());
		}

		Bean<?> bean = beans.iterator().next();

		CreationalContext<?> context = beanManager.createCreationalContext(bean);

		@SuppressWarnings("unchecked")
		T result = (T) beanManager.getReference(bean, bean.getBeanClass(),context);

		if(result != null)
			return bean.getName();

		return "";
	}

	/**
	 * Allows to perform dependency injection for instances which aren't managed by CDI.
	 * <p/>
	 * Attention:<br/>
	 * The resulting instance isn't managed by CDI; only fields annotated with @Inject get initialized.
	 *
	 * @param instance current instance
	 * @param <T> current type
	 * @return instance with injected fields (if possible - or null if the given instance is null)
	 */
	@SuppressWarnings("unchecked")
	public static <T> T injectBeans(T instance,BeanManager beanManager)
	{
		if (instance == null)
		{
			return null;
		}

		CreationalContext<T> creationalContext = beanManager.createCreationalContext(null);
		
		AnnotatedType<T> annotatedType = (AnnotatedType<T>) beanManager.createAnnotatedType(instance.getClass());
		InjectionTarget<T> injectionTarget = beanManager.createInjectionTarget(annotatedType);
		injectionTarget.inject(instance, creationalContext);
		
		return instance;
	}

}
