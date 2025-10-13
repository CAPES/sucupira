package br.gov.capes.arq.util;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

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
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface EnumPersistentValue {
}