package br.gov.capes.arq.parametrizacao;

import java.io.IOException;
import java.io.InputStream;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.web.ContextContainer;
/**
 * 
 * Unifica todos os *.properties da aplicação nessa classe
 * 
 * @author Mário Melo
 *
 */

@ApplicationScoped
public class PropriedadesBean {
	
	@Inject
	private ContextContainer container;
	
	@Produces
	@Named("versao")
	public String produzirNumeroVersao() {
		String versao = "ND";
		
		try {
			InputStream inputStream = container.getContext().getResourceAsStream("/META-INF/MANIFEST.MF");
			if(inputStream!= null) {
				Manifest manifest = new Manifest(inputStream);
				Attributes attributes = manifest.getMainAttributes();
				versao = attributes.getValue("Specification-Version");	
			}
			
		} catch (IOException e) {
			throw new ConfiguracaoAmbienteException("Ocorreu um erro ao recuperar numero de versão", e);
		}
		
		return versao;
	}

	
	// TODO: Change it to some hierarchical structure if required.
//	Map<String, Object> properties = new HashMap<>();
//
//	/**
//	 * Initializes the properties by reading and uniforming them.
//	 *
//	 * This method is called by the container only. It's not supposed to be invoked by the client directly.
//	 *
//	 * @throws IOException
//	 * in case of any property file access problem
//	 * @throws URISyntaxException
//	 */
//	@SuppressWarnings({ "rawtypes", "unchecked" })
//	@PostConstruct
//	private void init() throws IOException {
//		InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream("/META-INF/versao.properties");
//
//		Properties p = new Properties();
//		p.load(inputStream);
//		
//		// TODO: If required - notify if added key was already present in the map
//		properties.putAll(new HashMap<String, Object>((Map) p));
//	}
//
//	/**
//	 * Gets flat-file properties files accessible from the root of the given classloader.
//	 *
//	 * @param cl
//	 * classpath to be used when scanning for files.
//	 *
//	 * @return found property files.
//	 *
//	 * @throws IOException
//	 * if there was a problem while accessing resources using the <code>cl</code>.
//	 */
//	List<File> getPropertyFiles(ClassLoader cl) throws IOException {
//		List<File> result = new ArrayList<>();
//
//		Enumeration<URL> resources = cl.getResources("");
//
//		while (resources.hasMoreElements()) {
//			File resource = getFileFromURL(resources.nextElement());
//
//			File[] files = resource.listFiles(new PropriedadeFileFilter());
//			result.addAll(Arrays.asList(files));
//		}
//
//		return result;
//	}
//
//	/**
//	 * Converts URL resource to a File. Makes sure that invalid URL characters (e.g. whitespaces) won't
//	 * prevent us from accessing the valid file location.
//	 *
//	 * @param url
//	 * URL to be transformed
//	 *
//	 * @return File pointing to the given <code>url</code>.
//	 */
//	File getFileFromURL(URL url) {
//		File result;
//
//		try {
//			result = new File(url.toURI());
//		} catch (URISyntaxException e) {
//			result = new File(url.getPath());
//		}
//
//		return result;
//	}
//
//	/**
//	 * Returns property held under specified <code>key</code>. If the value is supposed to be of any other
//	 * type than {@link String}, it's up to the client to do appropriate casting.
//	 *
//	 * @param key
//	 * @return value for specified <code>key</code> or null if not defined.
//	 */
//	public String getValue(String key) {
//		Object value = properties.get(key);
//
//		return (value != null) ? String.valueOf(value) : null;
//	}
//
//	class PropriedadeFileFilter implements FileFilter {
//
//		@Override
//		public boolean accept(File pathname) {
//
//			// TODO: Is this even possible in real-life?
//			if (pathname == null) {
//				return false;
//			}
//
//			// We're not investigating sub-directories
//			boolean isDirectory = pathname.isDirectory();
//
//			/*
//			 * FIXME: Change to something more appropriate - user can have a dir named "classes" on the regular
//			 * path - should it also be scanned for 'properties'?
//			 */
//			boolean isWebInfResource = pathname.getAbsolutePath().contains("classes/");
//
//			if (isDirectory || !isWebInfResource) {
//				return false;
//			}
//
//			String extension = getExtension(pathname.getName());
//
//			if (extension.equals("properties")) {
//				return true;
//			} else {
//				return false;
//			}
//		}
//
//		/**
//		 * <p>
//		 * Returns filename extension. Returns empty String if no extension is defined. E.g.:
//		 * <ul>
//		 * <li><code>myFile.dat</code>, returns <code>dat</code></li>
//		 * <li><code>myFile.with.dots.properties</code>, returns <code>properties</code></li>
//		 * </ul>
//		 * </p>
//		 *
//		 * <p>
//		 * This method never returns null and is null-argument safe.
//		 * </p>
//		 *
//		 * @param filename
//		 * @return extension of the <code>filename</code> without the trailing dot.
//		 */
//		protected String getExtension(String filename) {
//			if (filename == null) {
//				return "";
//			}
//
//			int lastDotIdx = filename.lastIndexOf(".");
//
//			if (lastDotIdx == -1) {
//				return "";
//			}
//
//			return filename.substring(lastDotIdx + 1);
//		}
//	}
}