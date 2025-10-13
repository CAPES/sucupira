//
//import java.io.File;
//import java.io.IOException;
//import java.lang.annotation.Annotation;
//import java.lang.reflect.Field;
//import java.net.URL;
//import java.sql.Connection;
//import java.sql.DriverManager;
//import java.sql.SQLException;
//import java.sql.Statement;
//import java.util.ArrayList;
//import java.util.Enumeration;
//import java.util.List;
//
//import javax.persistence.Column;
//import javax.persistence.Embeddable;
//import javax.persistence.JoinColumn;
//import javax.persistence.Table;
//import javax.persistence.Transient;
//
//import org.jdom2.JDOMException;
//import org.junit.After;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.Mock;
//import org.powermock.core.classloader.annotations.PrepareForTest;
//import org.powermock.modules.junit4.PowerMockRunner;
//
//import br.gov.capes.arq.dao.ResourcesDatabaseProducer;
//
///**
//* <p>Executa um teste de integração de de todas as entidades mapeadas para verficiar se as colunas dessas entidades estão todas no banco.</p>
//*
//* @author Alysson Rodrigues
//* @vesion 1.0 - criação da classe.
//* @since 03/05/2016
//*
//*/
//@RunWith(PowerMockRunner.class)
//@PrepareForTest({ResourcesDatabaseProducer.class})
//public class TabelasEColunasTest {
//
//	/** Connexão com o banco de dados */
//	private Connection connection = null;
//	
//	/** Realizar um mock da classe dataSource do sistema. Normalmente necessário quando se usa JdbcTemplate, Quando é um Dao normal, pode-se realizar o mock diretamente da classe do DAO. */
//	@Mock
//	protected ResourcesDatabaseProducer dataBase;
//	
//	
//	@Before
//	public void setUp() throws Exception {
//		Class.forName("oracle.jdbc.driver.OracleDriver");
//		
//		//Para executar manualmente, se descomentar não commit isso, por favor.
//		String url = "jdbc:oracle:thin:@rac-dh:1521/teste";
//		String user = "websucupira";
//		String password = "websucup1r4";
//		
//		connection =  DriverManager.getConnection(url, user, password);
//		
//	}
//	
//	/**
//	 * <p>Testa se todas as colunas de das entidades mapeadas no banco existem no sistema. </p>
//	 */
//	@Test
//	public void testTodasColunasEntidade() throws JDOMException {
//		
//		List<String> erros = new ArrayList<String>();
//		
//		List<String> entidades = new ArrayList<String>();
//		
//		try {
//		
//			entidades = getClasses("br.gov.capes.sucupira");
//			
//			for (String descricaoEntidade : entidades) {
//			
//				try {
//						
//					if( ! descricaoEntidade.contains("dominio")) // não é uma de domínio
//						continue;
//					
//					String schema = "";
//					String tabela = "";
//					
//					Class<?> _class = Class.forName(descricaoEntidade);
//					
//					for (Annotation annotation : _class.getAnnotations()) {
//						if(annotation instanceof Table){
//							Table myAnnotation = (Table) annotation;
//							tabela = myAnnotation.name();
//							schema = myAnnotation.schema();
//						}
//			        }
//					
//					if(schema.isEmpty())
//						schema = "public";
//					if(tabela.isEmpty())
//						continue;
//					
//					List<String> colunas = recuperaColunasMapeadas(_class);
//					
//					executaVerificacaoMapeamento(schema, tabela, colunas);
//						
//				} catch (SQLException sqlEx) {
//					System.out.println(descricaoEntidade+": "+sqlEx.getMessage());
//					erros.add(descricaoEntidade+": "+sqlEx.getMessage());
//				}
//			}
//		
//		} catch (IOException io) {
//			Assert.fail(io.getMessage());
//		} catch (ClassNotFoundException e) {
//			Assert.fail(e.getMessage());
//		}  
//		
//		if(erros.size() == 0){
//			Assert.assertTrue(true);
//		}else
//			Assert.fail(erros.toString());
//		
//	}
//	
//	/**
//	 * <p>Verifica se todas as colunas e tabelas das classes mapeadas estão no banco executando um SELECT LIMIT 1 em todas as tabelas.</p>
//	 * 
//	 * @param schema
//	 * @param tabela
//	 * @param colunas
//	 * @return
//	 * @throws SQLException
//	 *  
//	 *
//	 */
//	public void executaVerificacaoMapeamento(String schema, String tabela, List<String> colunas) throws SQLException {
//		
//		String columasFormatadas = colunas.toString().replace("[", "").replace("]", "");
//		
//		if(columasFormatadas.trim().length() > 0){  
//		
//			String sql = "SELECT "+columasFormatadas+" FROM "+schema+"."+tabela+" where 1=1 and rownum = 1";
//		
//			Statement s;
//			
//			s = connection.createStatement( );
//			s.executeQuery(sql);
//		}
//		
//	}
//
//	/**
//	 * Recupera todas as colunas da tabela correspondente a classe a partir do mapeamento do jpa.
//	 * 
//	 * @param _class
//	 * @return
//	 *  
//	 * <p> Criado em:  03/05/2016  </p>
//	 *
//	 */
//	public List<String> recuperaColunasMapeadas(Class<?> _class) {
//
//		List<String> colunas = new ArrayList<String>();
//
//		for (Field field : _class.getDeclaredFields()) {
//
//			Annotation[] annotations = field.getDeclaredAnnotations();
//
//			if(naoPossuiColunaNaTabela(field)){ // se é uma constante de classe, não irá tá anotada.
//				continue;
//			}
//
//			for (Annotation annotation : annotations) {	
//				if(annotation instanceof Column){
//					Column myAnnotation  = getAnotacaoColumn(field);
//					if(myAnnotation != null){
//						if(! myAnnotation.name().isEmpty() ) // pula anotações sem nome.
//							colunas.add( myAnnotation.name() );
//					}
//				}else if(annotation instanceof JoinColumn){
//					JoinColumn myAnnotation  = getAnotacaoJoinColumn(field);
//					if(myAnnotation != null){
//						if(! myAnnotation.name().isEmpty() ) // pula anotações sem nome.
//							colunas.add( myAnnotation.name() );
//					}
//				}
//			}
//		}
//
//		return colunas;
//	}
//	
//	/**
//	 * Verifica se alguns dos mapeamentos são mapeamentos que não possui coluna na tabela. Exemplo: Campos com anotação JoinColumn ou Transiente 
//	 * @param annotations
//	 * @return
//	 *  
//	 *
//	 */
//	private boolean naoPossuiColunaNaTabela(Field field) {
//		
//			Annotation[] annotations = field.getDeclaredAnnotations();
//
//			for (Annotation annotation : annotations) {	
//				if(annotation instanceof Transient || annotation instanceof Embeddable){
//					return true;
//				}
//			}
//		return false;
//	}
//	
//	
//	/**
//	 * Retorna a anotação @Column do campo, se tiver, caso contrário retorna null
//	 * 
//	 * @param field
//	 * @return
//	 *  
//	 *
//	 */
//	private Column getAnotacaoColumn(Field field) {
//		
//		Annotation[] annotations = field.getDeclaredAnnotations();
//		
//		for (Annotation annotation : annotations) {	
//			if(annotation instanceof Column){
//				return (Column) annotation;
//			}
//		}
//		return null;
//	}
//	
//	/**
//	 * Retorna a anotação @Column do campo, se tiver, caso contrário retorna null
//	 * 
//	 * @param field
//	 * @return
//	 *  
//	 *
//	 */
//	private JoinColumn getAnotacaoJoinColumn(Field field) {
//		
//		Annotation[] annotations = field.getDeclaredAnnotations();
//		
//		for (Annotation annotation : annotations) {	
//			if(annotation instanceof JoinColumn){
//				return (JoinColumn) annotation;
//			}
//		}
//		return null;
//	}
//	
//	/**
//	 * Scans all classes accessible from the context class loader which belong to the given package and subpackages.
//	 *
//	 * @param packageName The base package
//	 * @return The classes
//	 * @throws ClassNotFoundException
//	 * @throws IOException
//	 */
//	public static List<String> getClasses(String packageName) throws ClassNotFoundException, IOException {
//		ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
//		assert classLoader != null;
//		String path = packageName.replace('.', '/');
//		Enumeration<URL> resources = classLoader.getResources(path);
//		List<File> dirs = new ArrayList<File>();
//		while (resources.hasMoreElements()) {
//			URL resource = resources.nextElement();
//			dirs.add(new File(resource.getFile()));
//		}
//		ArrayList<String> classes = new ArrayList<String>();
//		for (File directory : dirs) {
//			classes.addAll(findClasses(directory, packageName));
//		}
//		return classes;
//	}
//	
//	/**
//	 * Método recursivo utilizado para encontrar todas as classes de um diretório ou subdiretório.
//	 *
//	 * @param directory   Diretório Base
//	 * @param packageName O nome do pacote das classes
//	 * @return The classes
//	 * @throws ClassNotFoundException
//	 */
//	public static List<String> findClasses(File directory, String packageName) throws ClassNotFoundException {
//		List<String> classes = new ArrayList<String>();
//		if (!directory.exists()) {
//			return classes;
//		}
//		File[] files = directory.listFiles();
//		for (File file : files) {
//			if (file.isDirectory()) {
//				assert !file.getName().contains(".");
//				classes.addAll(findClasses(file, packageName + "." + file.getName()));
//			} else if (file.getName().endsWith(".class") && !(file.getName().endsWith("Dao.class")) && !(file.getName().endsWith("MBean.class")) && !(file.getName().startsWith("Processador"))) {
//				String c = packageName + '.' + file.getName().substring(0, file.getName().length() - 6);
//				classes.add(c);
//			}
//		}
//		return classes;
//	}
//	
//	@After
//	public void fecharConexao(){
//		try {
//			connection.close();
//		} catch (SQLException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//	}
//	
//}
