package br.gov.capes.arq.util;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Properties;

import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SessionImplementor;
import org.hibernate.internal.CoreMessageLogger;
import org.hibernate.usertype.EnhancedUserType;
import org.hibernate.usertype.ParameterizedType;
import org.jboss.logging.Logger;

/**
 * configura qual o item que será usado para identificar uma enumeração tanto
 * para persistencia como para recuperação do valor
 * 
 * Digamos que você tenha esta classe:
 * <p/>
 * 
 * <pre>
 * public enum TipoFisico {
 * 	FIXO(&quot;F&quot;, &quot;Fixo&quot;), CELULAR(&quot;C&quot;, &quot;Celular&quot;), FAX(&quot;X&quot;, &quot;Fax&quot;);
 * 
 * 	private final String codigo;
 * 	private final String descricao;
 * 
 * 	private TipoFisico(String codigo, String descricao) {
 * 		this.codigo = codigo;
 * 		this.descricao = descricao;
 * 	}
 * 
 * 	<b>&#064;EnumPersistentValue
 * 	public String getCodigo() {
 * 		return codigo;
 * 	}</b>
 * 
 * 	public String getDescricao() {
 * 		return descricao;
 * 	}
 * 
 * }
 * </pre>
 * 
 * esta anotaçãoo marca o valor que será de fato armazenado no banco de dados.
 * <p>
 * para esta anotação funcionar no mapeamento, é necessário fazer uso do custom
 * type {@link EnumType} da seguinte forma:
 * <p/>
 * 
 * <pre>
 * &#064;Column(name = &quot;cs_tipo_fisico&quot;)
 * <b>&#064;Type(type = &quot;br.gov.capes.cadastropessoas.util.hibernate.EnumType&quot;, parameters = @Parameter(name = &quot;enumClass&quot;, value = &quot;br.gov.capes.corporativo.pessoa.TipoFisico&quot;))</b>
 * &#064;Enumerated
 * private TipoFisico tipoFisico;
 * </pre>
 * 
 * 
 * @author carlosr
 * 
 */
@SuppressWarnings("rawtypes")
public class EnumType implements EnhancedUserType, ParameterizedType,
		Serializable {

	public static final String CLASSNAME = EnumType.class.getName();
	
	private static final long serialVersionUID = 1L;

	private static final CoreMessageLogger LOG = Logger.getMessageLogger(
			CoreMessageLogger.class, EnumType.class.getName());

	public static final String ENUM = "enumClass";
	public static final String SCHEMA = "schema";
	public static final String CATALOG = "catalog";
	public static final String TABLE = "table";
	public static final String COLUMN = "column";
	public static final String TYPE = "type";

	private Class<? extends Enum> enumClass;
	private transient Object[] enumValues;
	private int sqlType = Types.VARCHAR; // before any guessing

	public int[] sqlTypes() {
		return new int[] { sqlType };
	}

	public Class<? extends Enum> returnedClass() {
		return enumClass;
	}

	public boolean equals(Object x, Object y) throws HibernateException {
		return x == y;
	}

	public int hashCode(Object x) throws HibernateException {
		return x == null ? 0 : x.hashCode();
	}

	public Object nullSafeGet(ResultSet rs, String[] names,
			SessionImplementor session, Object owner)
			throws HibernateException, SQLException {
		Object object = rs.getObject(names[0]);
		if (rs.wasNull()) {
			if (LOG.isTraceEnabled())
				LOG.tracev("Returning null as column {0}", names[0]);
			return null;
		}

		return from(object);

	}

	public void nullSafeSet(PreparedStatement st, Object value, int index,
			SessionImplementor session) throws HibernateException, SQLException {
		if (value == null) {
			if (LOG.isTraceEnabled())
				LOG.tracev("Binding null to parameter: {0}", index);
			st.setNull(index, sqlType);
		} else {
			Object enumValue = to(value);
			if (LOG.isTraceEnabled())
				LOG.tracev("Binding '{0}' to parameter: {1}", enumValue, index);
			st.setObject(index, enumValue);
		}
	}

	public Object deepCopy(Object value) throws HibernateException {
		return value;
	}

	public boolean isMutable() {
		return false;
	}

	public Serializable disassemble(Object value) throws HibernateException {
		return (Serializable) value;
	}

	public Object assemble(Serializable cached, Object owner)
			throws HibernateException {
		return cached;
	}

	public Object replace(Object original, Object target, Object owner)
			throws HibernateException {
		return original;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void setParameterValues(Properties parameters) {
		if (parameters == null)
			throw new IllegalArgumentException(
					"not found parameter enumClass in enum type");

		if (parameters.get("enumClass") == null)
			throw new IllegalArgumentException(
					"not found parameter enumClass in enum type");

		String classe = (String) parameters.get("enumClass");
		try {
			enumClass = (Class<? extends Enum>) Class.forName(classe);
		} catch (Exception e) {
			throw new RuntimeException("cannot get class " + classe);
		}
	}

	/**
	 * Lazy init of {@link #enumValues}.
	 */
	private void initEnumValues() {
		if (enumValues == null) {
			this.enumValues = enumClass.getEnumConstants();
			if (enumValues == null) {
				throw new NullPointerException("Failed to init enumValues");
			}
		}
	}

	public String objectToSQLString(Object value) {
		return '\'' + to(value).toString() + '\'';
	}

	public String toXMLString(Object value) {
		return to(value).toString();
	}

	public Object fromXMLString(String xmlValue) {
		return from(xmlValue);
	}

	private Object to(Object value) {
		initEnumValues();
		Method[] methods = value.getClass().getDeclaredMethods();
		Object valueToPersist = null;
		for (Method method : methods) {
			if (method.isAnnotationPresent(EnumPersistentValue.class)) {

				try {
					valueToPersist = method.invoke(value);
					return valueToPersist;
				} catch (Exception e) {
					throw new IllegalArgumentException(
							"Cannot recouver value of persistent value in "
									+ enumClass);
				}
			}
		}
		throw new IllegalArgumentException(
				"Unknown persistentValue annotation in methods of enum "
						+ enumClass);
	}

	private Object from(Object object) {
		initEnumValues();
		for (Object value : enumValues) {
			Method[] methods = value.getClass().getDeclaredMethods();
			for (Method method : methods) {
				if (method.isAnnotationPresent(EnumPersistentValue.class)) {
					try {
						Object valueRecover = method.invoke(value);
						
						//Adicionada a converção para garantir equivalência de tipos
						String valueRecoverString = String.valueOf(valueRecover);
						String objectString = String.valueOf(object);
						if (valueRecoverString.equals(objectString)) {
							return value;
						}
					} catch (Exception e) {
						throw new IllegalArgumentException(
								"Cannot recouver value of persistent value in "
										+ enumClass);

					}
				}
			}
		}
		throw new IllegalArgumentException(
				"Unknown persistentValue annotation in methods of enum "
						+ enumClass + "from value : " + object);
	}
}