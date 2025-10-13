/*
 * Universidade Federal do Rio Grande do Norte
 * Superintendência de Informática 
 * Diretoria de Sistemas
 * 
 * Criado em: 08/07/2007
 */
package br.gov.capes.arq.util;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.beanutils.PropertyUtils;

/**
 * Classe utilitária para auxiliar o trabalho com a
 * API de Reflection.
 *
 * @author David Pereira
 * @author Gleydson Lima
 */
public class ReflectionUtil  {

	/**
	 * Dada uma classe e o nome de um atributo, este método retorna
	 * o objeto Field referente ao atributo na classe
	 * 
	 * @param classe
	 * @param fieldName
	 * @return
	 */
	public static Field getField(Class<?> classe, String fieldName) {
		while (classe != null) {
			Field[] fields = classe.getDeclaredFields();

			if (fields != null && fields.length > 0) {
				for (Field f : fields) {
					if (fieldName.equals(f.getName()))
						return f;
				}
			}
			classe = classe.getSuperclass();
		}
		return null;
	}
	
	/**
	 * Dada uma classe e uma expressão, este método retorna
	 * o objeto Field referente ao atributo na classe
	 * 
	 * @param classe
	 * @param expression
	 * @return
	 */
	public static Field getExpressionField(Class<?> classe, String expression) {
		String[] partes = expression.split("\\.");
		Class<?> tipoParte = classe;
		Field atributoParte = null;
		
		for (String parte : partes) {
			atributoParte = getField(tipoParte, parte);
			tipoParte = atributoParte.getType();
		}
		
		return atributoParte;
	}

	/**
	 * Método responsável por fazer a busca de um atributo em uma classe
	 * 
	 * @param classe
	 * @param fieldName
	 * @return
	 */
	public static boolean hasField(Class<?> classe, String fieldName) {
		return getField(classe, fieldName) != null;
	}

	/**
	 * Método retorna uma lista de objetos Field com os atributos da classe que possuem a anotação
	 * 
	 * @param classe
	 * @param annotation
	 * @return
	 */
	public static List<Field> findFieldsWithAnnotation(Class<?> classe, Class<?> annotation) {
		List<Field> result = new ArrayList<Field>();

		while (classe != null) {
			Field[] fields = classe.getDeclaredFields();
			if (fields != null && fields.length > 0) {
				for (Field f : fields) {
					if (hasAnnotation(f, annotation))
						result.add(f);
				}
			}
			classe = classe.getSuperclass();
		}
		return result;
	}
	
	/**
	 * Método que retorna o objeto Field com o atributo da classe que possue a anotação
	 * 
	 * OBSERVAÇÃO: caso a notacao possa ser usada em mais de um atributo 
	 * deve-se usar o métdo findFieldsWithAnnotation.
	 * 
	 * @param classe
	 * @param annotation
	 * @return
	 */
	public static Field findFieldWithAnnotation(Class<?> classe, Class<?> annotation) {

		while (classe != null) {
			Field[] fields = classe.getDeclaredFields();
			if (fields != null && fields.length > 0) {
				for (Field f : fields) {
					if (hasAnnotation(f, annotation))
						return f;
				}
			}
			classe = classe.getSuperclass();
		}
		return null;
	}

	/**
	 * Dado um AnnotatedElement, retorna true se a anotação existir no Annotated
	 * Element, e false caso contrário
	 * 
	 * @param element
	 * @param annotation
	 * @return
	 */
	public static boolean hasAnnotation(AnnotatedElement element, Class<?> annotation) {
		return getAnnotation(element, annotation) != null;
	}

	/**
	 * Dado um AnnotatedElement, retorna a instância da anotação com os
	 * valores que foram definidos para o annotated element
	 * 
	 * @param element
	 * @param annotation
	 * @return
	 */
	public static Annotation getAnnotation(AnnotatedElement element, Class<?> annotation) {
		Annotation[] annotations = element.getDeclaredAnnotations();
		if (annotations != null && annotations.length > 0) {
			for (Annotation a : annotations) {
				if (annotation.equals(a.annotationType())) {
					return a;
				}
			}
		}
		return null;
	}

	/**
	 * Identifica se um atributo de uma classe é estático ou não
	 * 
	 * @param f
	 * @return
	 */
	public static boolean isStatic(Field f) {
		return Modifier.isStatic(f.getModifiers());
	}
	
	/**
	 * Altera o valor de um atributo em um objeto
	 * 
	 * @param object
	 * @param field
	 * @param value
	 */
	public static void setFieldValue(Object object, Field field, Object value) {

		try {
			// Seta o atributo para acessível, se nao estiver
			boolean changedAccessibility = false;
			if (!field.isAccessible()) {
				field.setAccessible(true);
				changedAccessibility = true;
			}

			field.set(object, value);

			// Volta o atributo para nao acessivel, se tiver mudado
			if (changedAccessibility) {
				field.setAccessible(false);
			}
		} catch (Exception e) {
			throw new RuntimeException("Não foi possível alterar o valor do atributo " + field.getName() + ": " + e.getMessage());
		}

	}

	/**
	 * Altera o valor de um atributo em um objeto
	 * 
	 * @param object
	 * @param fieldName
	 * @param value
	 */
	public static void setFieldValue(Object object, String fieldName, Object value) {
		Field field = getField(object.getClass(), fieldName);
		setFieldValue(object, field, value);
	}

	/**
	 * Retorna o valor de um atributo em um objeto. É necessário
	 * passar o objeto e um Field representando o atributo
	 * 
	 * @param object
	 * @param field
	 * @return
	 */
	public static Object getFieldValue(Object object, Field field) {

		try {

			// Seta o atributo para acessível, se nao estiver
			boolean changedAccessibility = false;
			if (!field.isAccessible()) {
				field.setAccessible(true);
				changedAccessibility = true;
			}

			Object value = field.get(object);

			// Volta o atributo para nao acessivel, se tiver mudado
			if (changedAccessibility) {
				field.setAccessible(false);
			}

			return value;
		} catch (Exception e) {
			throw new RuntimeException("Não foi possível pegar o valor do atributo " + field.getName() + ": " + e.getMessage());
		}

	}

	/**
	 * Retorna o valor de um atributo em um objeto passando uma string como atributo
	 * 
	 * @param object
	 * @param nomeAtributo
	 * @return
	 */
	public static Object getFieldValue(Object object, String nomeAtributo) {
		return getFieldValue(object, getField(object.getClass(), nomeAtributo));
	}
	
	/**
	 * Retorna um objeto Method de uma classe de acordo com o nome passado
	 * como parâmetro
	 * 
	 * @param classe
	 * @param methodName
	 * @return
	 */
	public static Method getMethod(Class<?> classe, String methodName) {
		Method[] methods = classe.getDeclaredMethods();

		if (methods != null && methods.length > 0) {
			for (Method m : methods) {
				if (methodName.equals(m.getName()))
					return m;
			}
		}

		return null;
	}

	/**
	 * Retorna um objeto que representa o valor do atributo de uma anotação
	 * 
	 * @param an
	 * @param atributo
	 * @return
	 * @throws Exception
	 */
	public static Object getValueAnnotation(Annotation an, String atributo) throws Exception {
		try {
			if (an != null) {
				for (Method m : an.annotationType().getDeclaredMethods()) {
					if (m.getName().equals(atributo))
						return m.invoke(an);
				}
			}
		} catch (Exception e) {
			throw new Exception();

		}

		return null;
	}
	
	
	/**
	 * Dado um objeto e uma string com o nome de um método, invoca o método e retorna o 
	 * valor retornado por ele
	 * 
	 * @param object
	 * @param methodName
	 * @return
	 */
	public static Object getMethodReturnValue(Object object, String methodName) {

		Method method = getMethod(object.getClass(), methodName);

		try {

			// Seta o atributo para acessível, se nao estiver
			boolean changedAccessibility = false;
			if (!method.isAccessible()) {
				method.setAccessible(true);
				changedAccessibility = true;
			}

			Object value = method.invoke(object, (Object[]) null);

			// Volta o atributo para nao acessivel, se tiver mudado
			if (changedAccessibility) {
				method.setAccessible(false);
			}

			return value;
		} catch (Exception e) {
			throw new RuntimeException("Não foi possível pegar o valor do método " + method.getName() + ": " + e.getMessage());
		}

	}

	@SuppressWarnings("unchecked")
	public static <T> Class<T> getParameterizedTypeClass(Object o) {
		Class<T> classe = null;
		Type type = o.getClass().getGenericSuperclass();
		loop:
			while (true) {
				if (type instanceof ParameterizedType) {
					Type[] arguments = ((ParameterizedType)type).getActualTypeArguments();
					for (Type argument : arguments) {
						if (argument instanceof Class) {
							classe = (Class<T>) argument;
							break loop;
						}
					}
				} else {
					try {
						Method classField = o.getClass().getDeclaredMethod("getClasse");
						classe = (Class<T>) classField.invoke(o);
						break loop;
					} catch (Exception e) {
					}
				}
				type = ((Class<?>)type).getGenericSuperclass();
				if (type == null || type == Object.class) {
					return null;
				}
			}
		return classe;
	}
	
	/**
	 * Método responsável em criar uma instância em uma classe
	 * 
	 * @param classe
	 * @return
	 */
	public static <T> T instantiateClass(Class<T> classe) {
		try {
			return classe.newInstance();
		} catch (Exception e) {
			throw new RuntimeException("Não foi possível criar uma nova instância da classe '" + classe.getName() + "'.");
		}
	}
	
	/**
	 * Retorna uma propriedade
	 * 
	 * @param obj
	 * @param nomeAtributo
	 * @return
	 */
	public static Object getProperty(Object obj, String nomeAtributo) {
		try {
			return PropertyUtils.getProperty(obj, nomeAtributo);
		} catch (IllegalAccessException e) {
			throw new RuntimeException("Não foi possível pegar a propriedade " + nomeAtributo + " do objeto " + obj);
		} catch (InvocationTargetException e) {
			throw new RuntimeException("Não foi possível pegar a propriedade " + nomeAtributo + " do objeto " + obj);
		} catch (NoSuchMethodException e) {
			throw new RuntimeException("Não foi possível pegar a propriedade " + nomeAtributo + " do objeto " + obj);
		}
	}

	public static void setProperty(Object obj, String nomeAtributo, Object valor) throws Exception {
		try {
			PropertyUtils.setProperty(obj, nomeAtributo, valor);
		} catch (IllegalAccessException e) {
			throw new Exception();
		} catch (InvocationTargetException e) {
			throw new Exception();
		} catch (NoSuchMethodException e) {
			throw new Exception();
		}
	}
	
	@SuppressWarnings("unchecked")
	public static <T> T newInstance(String className) {
		try {
			return (T) Class.forName(className).newInstance();
		} catch (Exception e) {
			throw new RuntimeException(
					"Não foi possível criar uma nova instância da classe '"
							+ className + "'.");
		}
	}
	
	@SuppressWarnings("unchecked")
	public static <T> T newInstance(Class<?> className) {
		try {
			return (T) className.newInstance();
		} catch (Exception e) {
			throw new RuntimeException(
					"Não foi possível criar uma nova instância da classe '"
							+ className + "'.");
		}
	}
	
}